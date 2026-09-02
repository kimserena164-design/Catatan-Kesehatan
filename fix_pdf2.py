import sys

with open("app/src/main/java/com/example/util/PdfExportHelper.kt", "r") as f:
    content = f.read()

part1 = """                val kolTgStr = "${record.totalCholesterol ?: "-"}/${record.triglycerides ?: "-"}""""
replacement1 = """                val kolTgStr = "${record.totalCholesterol ?: "-"}/${record.triglycerides ?: "-"}""""
content = content.replace(part1, replacement1)

with open("app/src/main/java/com/example/util/PdfExportHelper.kt", "w") as f:
    f.write(content)
