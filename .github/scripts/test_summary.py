"""Résume en Markdown les résultats de `./mvnw verify` : tests et couverture des lignes."""

import csv
import sys
import xml.etree.ElementTree as ET
from collections import Counter
from pathlib import Path

ROOT_PACKAGE = "com.dim.taskmanager"
DOMAINS = ("auth", "user", "project", "task")


def summarize_tests(reports_dir):
    totals = Counter()
    failed_tests = []
    for report in sorted(reports_dir.glob("TEST-*.xml")):
        for case in ET.parse(report).getroot().iter("testcase"):
            totals["total"] += 1
            if case.find("failure") is not None or case.find("error") is not None:
                totals["failed"] += 1
                failed_tests.append(f"{case.get('classname').split('.')[-1]}.{case.get('name')}")
            elif case.find("skipped") is not None:
                totals["skipped"] += 1

    if not totals["total"]:
        return ["## Tests", "", "Aucun résultat : la compilation a sans doute échoué."]

    passed = totals["total"] - totals["failed"] - totals["skipped"]
    lines = [
        "## Tests", "",
        "| Réussis | Échoués | Ignorés | Total |",
        "| ---: | ---: | ---: | ---: |",
        f"| {passed} | {totals['failed']} | {totals['skipped']} | {totals['total']} |",
    ]
    if failed_tests:
        lines += ["", "Tests échoués :", ""] + [f"- `{name}`" for name in failed_tests]
    return lines


def summarize_coverage(csv_file):
    if not csv_file.exists():
        return ["## Couverture", "", "Non calculée, car les tests n'ont pas tous réussi."]

    covered, total = Counter(), Counter()
    with csv_file.open(encoding="utf-8") as file:
        for row in csv.DictReader(file):
            domain = row["PACKAGE"].removeprefix(ROOT_PACKAGE).strip(".").split(".")[0]
            lines_covered = int(row["LINE_COVERED"])
            lines_total = lines_covered + int(row["LINE_MISSED"])
            for key in (domain, "Ensemble"):
                covered[key] += lines_covered
                total[key] += lines_total

    lines = ["## Couverture des lignes", "", "| Domaine | Couverture | Lignes |", "| --- | ---: | ---: |"]
    for key in (*DOMAINS, "Ensemble"):
        if total[key]:
            lines.append(f"| {key} | {100 * covered[key] / total[key]:.1f} % | {covered[key]} / {total[key]} |")
    return lines


if __name__ == "__main__":
    target = Path(sys.argv[1])
    print("\n".join([
        *summarize_tests(target / "surefire-reports"),
        "",
        *summarize_coverage(target / "site" / "jacoco" / "jacoco.csv"),
    ]))
