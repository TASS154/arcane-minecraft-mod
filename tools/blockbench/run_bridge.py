#!/usr/bin/env python3
"""Manda uma lista de comandos ao plugin arcane_bridge do Blockbench, um por vez (stdlib).

Uso: python tools/blockbench/run_bridge.py tools/blockbench/models/<id>.commands.json [--timeout 180]

O plugin le bridge/command.json a cada segundo (um Blockbench em segundo plano pode demorar ate ~1 min por comando),
apaga o arquivo e grava bridge/result.json com o mesmo id. Aqui cada comando so sai depois do resultado do anterior;
a primeira falha (ok=false) ou o tempo esgotado interrompe a lista. Cada resultado vai para a saida.
"""
import argparse
import json
import pathlib
import sys
import time

BRIDGE = pathlib.Path(__file__).resolve().parent / "bridge"
CMD, RESULT = BRIDGE / "command.json", BRIDGE / "result.json"


def result_for(cmd_id):
    try:
        data = json.loads(RESULT.read_text(encoding="utf8"))
    except (OSError, ValueError):
        return None
    return data if data.get("id") == cmd_id else None


def send(cmd, timeout):
    CMD.write_text(json.dumps(cmd), encoding="utf8")
    end = time.time() + timeout
    while time.time() < end:
        r = result_for(cmd["id"])
        if r is not None:
            return r
        time.sleep(1.0)
    raise TimeoutError("sem resposta do bridge ao comando " + cmd["id"])


def main(argv):
    parser = argparse.ArgumentParser()
    parser.add_argument("commands")
    parser.add_argument("--timeout", type=float, default=180.0)
    args = parser.parse_args(argv)
    commands = json.loads(pathlib.Path(args.commands).read_text(encoding="utf8"))
    BRIDGE.mkdir(parents=True, exist_ok=True)
    for cmd in commands:
        r = send(cmd, args.timeout)
        print(json.dumps(r, ensure_ascii=False), flush=True)
        if not r.get("ok"):
            print("falhou em " + cmd["id"], file=sys.stderr)
            return 1
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
