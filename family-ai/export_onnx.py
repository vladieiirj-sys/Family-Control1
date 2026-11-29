import argparse
import json
from pathlib import Path
import numpy as np
import torch
import onnx
import onnxruntime as ort
from train_language import FamilyLM

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("checkpoint")
    parser.add_argument("--output", default="family_lm.onnx")
    args = parser.parse_args()
    checkpoint = torch.load(args.checkpoint, map_location="cpu", weights_only=True)
    vocab = checkpoint["vocab"]
    model = FamilyLM(len(vocab), context=checkpoint["context"])
    model.load_state_dict(checkpoint["weights"])
    model.eval()
    torch.backends.mha.set_fastpath_enabled(False)
    sample = torch.zeros((1, model.context), dtype=torch.long)
    with torch.no_grad():
        torch.onnx.export(model, sample, args.output, input_names=["tokens"],
                          output_names=["logits"], opset_version=17, dynamo=False)
    onnx.checker.check_model(args.output)
    session = ort.InferenceSession(args.output, providers=["CPUExecutionProvider"])
    for seed in range(3):
        rng = np.random.default_rng(seed)
        tokens = rng.integers(0, len(vocab), size=(1, model.context), dtype=np.int64)
        with torch.no_grad():
            expected = model(torch.from_numpy(tokens)).numpy()
        actual = session.run(["logits"], {"tokens": tokens})[0]
        np.testing.assert_allclose(actual, expected, rtol=1e-3, atol=1e-4)
    Path(args.output).with_suffix(".json").write_text(json.dumps({
        "version": 1, "vocab": vocab, "context": model.context,
        "experimental": True, "input": "tokens", "output": "logits"
    }, ensure_ascii=False), encoding="utf-8")
    print("ONNX numerical parity passed")

if __name__ == "__main__":
    main()
