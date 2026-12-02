#!/usr/bin/env python3
# dws-suite-hook — installed into <project>/.claude/hooks/ by /dws-init (init.py). Do not edit here.
# Forwards a Claude Code hook call to the suite's real hook script, located via $DWS_SUITE_ROOT or
# ~/.claude/dws-suite-root, so no machine-specific path lands in the shared .claude/settings.json.
# Usage (settings.json):  python "$CLAUDE_PROJECT_DIR/.claude/hooks/dws_hook.py" dws_guard.py | dws_approve.py
# If the suite cannot be found: the guard FAILS CLOSED while a DWS run is active (.dws/run.json exists),
# and stays neutral otherwise; the approval hook blocks the /dws-approve prompt with the reason.
import json
import os
import runpy
import sys

name = sys.argv[1] if len(sys.argv) > 1 else "dws_guard.py"
record = os.path.join(os.path.expanduser("~"), ".claude", "dws-suite-root")
root = os.environ.get("DWS_SUITE_ROOT", "")
if not root and os.path.exists(record):
    with open(record, encoding="utf-8") as fh:
        root = fh.read().strip()
target = os.path.join(root, "DevWorkflowSuite", "guard", name)

if name not in ("dws_guard.py", "dws_approve.py") or not os.path.isfile(target):
    project = os.environ.get("CLAUDE_PROJECT_DIR", os.getcwd())
    why = f"DWS {name} not found under the suite root ({root or 'unset'}) — run /dws-init"
    if name == "dws_approve.py":
        raw = sys.stdin.read()
        if "dws-approve" in raw:
            print(json.dumps({"decision": "block", "reason": why}))
    elif os.path.exists(os.path.join(project, ".dws", "run.json")):
        print(json.dumps({"hookSpecificOutput": {"hookEventName": "PreToolUse", "permissionDecision": "deny",
                                                 "permissionDecisionReason": why + " (blocked: a DWS run is active)"}}))
    sys.exit(0)

sys.argv = [target]
runpy.run_path(target, run_name="__main__")
