#!/usr/bin/env python3
"""Convert Maven Surefire XML reports into RELION's initial common JSON envelope."""
import glob
import json
import os
import xml.etree.ElementTree as ET
from datetime import datetime, timezone

files = sorted(glob.glob("target/surefire-reports/TEST-*.xml"))
tests = []
totals = {"total": 0, "passed": 0, "failed": 0, "skipped": 0}
for filename in files:
    root = ET.parse(filename).getroot()
    for case in root.findall(".//testcase"):
        failure = case.find("failure")
        error = case.find("error")
        skipped = case.find("skipped")
        status = "failed" if failure is not None or error is not None else ("skipped" if skipped is not None else "passed")
        item = {
            "name": case.attrib.get("name", ""),
            "suite": case.attrib.get("classname", ""),
            "duration_seconds": float(case.attrib.get("time", "0") or 0),
            "status": status,
            "failure_message": ((failure if failure is not None else error).attrib.get("message", "") if failure is not None or error is not None else None),
            "failure_detail": ((failure if failure is not None else error).text if failure is not None or error is not None else None),
        }
        tests.append(item)
        totals["total"] += 1
        totals[status] += 1

payload = {
    "schema_version": "1.0",
    "project": os.getenv("GITHUB_REPOSITORY", "local"),
    "framework": "selenium",
    "execution_id": os.getenv("GITHUB_RUN_ID", "local-" + datetime.now(timezone.utc).isoformat()),
    "run_attempt": int(os.getenv("GITHUB_RUN_ATTEMPT", "1")),
    "branch": os.getenv("GITHUB_REF_NAME", "local"),
    "commit": os.getenv("GITHUB_SHA", ""),
    "run_url": os.getenv("GITHUB_SERVER_URL", "") + "/" + os.getenv("GITHUB_REPOSITORY", "") + "/actions/runs/" + os.getenv("GITHUB_RUN_ID", ""),
    "generated_at": datetime.now(timezone.utc).isoformat(),
    "summary": totals,
    "tests": tests,
}
os.makedirs("target", exist_ok=True)
with open("target/relion-results.json", "w", encoding="utf-8") as handle:
    json.dump(payload, handle, indent=2)
print(f"Wrote RELION report: {totals}")
