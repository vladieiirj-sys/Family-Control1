"""Experimental character-level language model, trained from random weights.
Use only consented, non-sensitive training text. Not suitable for child safety decisions.
"""
import argparse
from pathlib import Path
import torch
from torch import nn

class FamilyLM(nn.Module):
    def __init__(self, vocab, context=128, width=128):
        super().__init__()
        self.context = context
        self.embedding = nn.Embedding(vocab, width)
        self.position = nn.Embedding(context, width)
        self.blocks = nn.TransformerEncoder(
            nn.TransformerEncoderLayer(width, 4, width*4, dropout=0.1, batch_first=True),
            num_layers=3)
        self.head = nn.Linear(width, vocab)

    def forward(self, tokens):
        n = tokens.shape[1]
        x = self.embedding(tokens) + self.position(torch.arange(n, device=tokens.device))
        mask = torch.ones(n, n, dtype=torch.bool, device=tokens.device).triu(1)
        return self.head(self.blocks(x, mask=mask))

    @torch.no_grad()
    def generate(self, tokens, count=120):
        self.eval()
        for _ in range(count):
            logits = self(tokens[:, -self.context:])[:, -1]
            next_token = torch.multinomial(logits.softmax(-1), 1)
            tokens = torch.cat((tokens, next_token), dim=1)
        return tokens

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("corpus", type=Path)
    parser.add_argument("--steps", type=int, default=500)
    parser.add_argument("--output", default="family_lm.pt")
    args = parser.parse_args()
    torch.manual_seed(42)
    corpus = args.corpus.read_text(encoding="utf-8")
    if len(corpus) < 10000:
        raise ValueError("Provide at least 10000 characters of non-sensitive training text")
    vocab = sorted(set(corpus))
    lookup = {c:i for i,c in enumerate(vocab)}
    tokens = torch.tensor([lookup[c] for c in corpus])
    split = int(len(tokens)*0.9)
    train, valid = tokens[:split], tokens[split:]
    device = "cuda" if torch.cuda.is_available() else "cpu"
    model = FamilyLM(len(vocab)).to(device)
    optimizer = torch.optim.AdamW(model.parameters(), lr=0.0003)
    def loss_for(data):
        starts = torch.randint(len(data)-model.context, (16,))
        x = torch.stack([data[i:i+model.context] for i in starts]).to(device)
        y = torch.stack([data[i+1:i+model.context+1] for i in starts]).to(device)
        return nn.functional.cross_entropy(model(x).flatten(0,1), y.flatten())
    for step in range(args.steps):
        model.train()
        optimizer.zero_grad()
        loss = loss_for(train)
        loss.backward()
        nn.utils.clip_grad_norm_(model.parameters(), 1.0)
        optimizer.step()
        if step % 100 == 0 or step == args.steps-1:
            model.eval()
            with torch.no_grad():
                validation = sum(loss_for(valid).item() for _ in range(5))/5
            print(step, "train", loss.item(), "validation", validation)
    torch.save({"weights": model.state_dict(), "vocab": vocab, "context": model.context}, args.output)
    sample = model.generate(tokens[:1].view(1,1).to(device))
    print("Experimental sample:", "".join(vocab[i] for i in sample[0].tolist()))

if __name__ == "__main__":
    main()
