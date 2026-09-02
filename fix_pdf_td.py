import sys

with open("app/src/main/java/com/example/util/PdfExportHelper.kt", "r") as f:
    content = f.read()

part1 = '                val tdStr = if (record.systolic != null && record.diastolic != null) "${record.systolic}/${record.diastolic}" else "-"'
replacement1 = '                val tdStr = if (record.systolic != null && record.diastolic != null) "${record.systolic}/${record.diastolic}" + (if (record.heartRate != null) " (${record.heartRate})" else "") else if (record.heartRate != null) "(${record.heartRate})" else "-"'
content = content.replace(part1, replacement1)

with open("app/src/main/java/com/example/util/PdfExportHelper.kt", "w") as f:
    f.write(content)
