"""Offline experimental inference. Never use generated text to enforce parental rules."""
import argparse
import torch
from train_language import FamilyLM

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("checkpoint")
    parser.add_argument("prompt")
    parser.add_argument("--tokens", type=int, default=120)
    args = parser.parse_args()
    if not 1 <= args.tokens <= 512:
        parser.error("--tokens must be between 1 and 512")
    checkpoint = torch.load(args.checkpoint, map_location="cpu", weights_only=True)
    vocab = checkpoint["vocab"]
    lookup = {c:i for i,c in enumerate(vocab)}
    model = FamilyLM(len(vocab), context=checkpoint["context"])
    model.load_state_dict(checkpoint["weights"])
    ids = [lookup[c] for c in args.prompt if c in lookup]
    if not ids:
        parser.error("Prompt contains no recognized characters")
    torch.manual_seed(42)
    output = model.generate(torch.tensor([ids]), count=args.tokens)
    print("Experimental output (not verified):")
    print("".join(vocab[i] for i in output[0, len(ids):].tolist()))

if __name__ == "__main__":
    main()
