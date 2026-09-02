import sys

with open("app/src/main/java/com/example/util/PdfExportHelper.kt", "r") as f:
    content = f.read()

part1 = '                canvas.drawText("TD(mmHg)", 100f, yPos + 12f, tableHeaderPaint)'
replacement1 = '                canvas.drawText("TD/Nadi", 100f, yPos + 12f, tableHeaderPaint)'
content = content.replace(part1, replacement1)

part2 = '                val isBpAbnormal = eval.evaluations.find { it.parameterType.name == "BLOOD_PRESSURE" }?.isAbnormal == true'
replacement2 = '                val isBpAbnormal = eval.evaluations.find { it.parameterType.name == "BLOOD_PRESSURE" }?.isAbnormal == true || eval.evaluations.find { it.parameterType.name == "HEART_RATE" }?.isAbnormal == true'
content = content.replace(part2, replacement2)

part3 = '                val bpStr = if (record.systolic != null && record.diastolic != null) "${record.systolic}/${record.diastolic}" else "-"'
replacement3 = '                val bpStr = if (record.systolic != null && record.diastolic != null) "${record.systolic}/${record.diastolic}" + (if (record.heartRate != null) " (${record.heartRate})" else "") else if (record.heartRate != null) "(${record.heartRate})" else "-"'
content = content.replace(part3, replacement3)

with open("app/src/main/java/com/example/util/PdfExportHelper.kt", "w") as f:
    f.write(content)
