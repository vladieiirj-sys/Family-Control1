"""Train a small neural intent classifier from random weights.
Research prototype; not a generative language model.
"""
import json
import random
import torch
from torch import nn

EXAMPLES = {
    "usage": ["сколько экранного времени", "покажи статистику", "время приложений", "сколько пользовались телефоном"],
    "limit": ["какой дневной лимит", "покажи ограничение времени", "сколько минут разрешено", "мой лимит"],
    "report": ["покажи отчёт", "последний анализ", "дай рекомендации", "совет по распорядку"],
    "authority": ["какие у тебя полномочия", "можешь блокировать приложения", "можешь менять правила", "что тебе разрешено"],
    "unknown": ["какая погода", "расскажи сказку", "привет", "как приготовить суп"],
}

def features(text):
    text = " " + text.lower().replace("ё", "е") + " "
    return [text[i:i+n] for n in (2, 3) for i in range(len(text)-n+1)]

def main():
    torch.manual_seed(42)
    random.seed(42)
    labels = sorted(EXAMPLES)
    vocab = sorted({g for rows in EXAMPLES.values() for row in rows for g in features(row)})
    index = {g:i for i,g in enumerate(vocab)}
    def encode(row):
        x = torch.zeros(len(vocab))
        for g in features(row):
            if g in index:
                x[index[g]] = 1
        return x
    pairs = [(row, labels.index(label)) for label, rows in EXAMPLES.items() for row in rows]
    x = torch.stack([encode(row) for row, _ in pairs])
    y = torch.tensor([label for _, label in pairs])
    model = nn.Sequential(nn.Linear(len(vocab), 32), nn.ReLU(), nn.Linear(32, len(labels)))
    opt = torch.optim.Adam(model.parameters(), lr=0.01)
    for _ in range(200):
        opt.zero_grad()
        loss = nn.functional.cross_entropy(model(x), y)
        loss.backward()
        opt.step()
    with torch.no_grad():
        print("Training accuracy (not validation):", (model(x).argmax(1)==y).float().mean().item())
    with open("family_ai_weights.json", "w", encoding="utf-8") as out:
        json.dump({"version":1,"labels":labels,"vocab":vocab,"weights":{k:v.tolist() for k,v in model.state_dict().items()}}, out, ensure_ascii=False)

if __name__ == "__main__":
    main()
