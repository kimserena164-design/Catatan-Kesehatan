import sys

with open("app/src/main/java/com/example/util/PdfExportHelper.kt", "r") as f:
    content = f.read()

part1 = """                canvas.drawText("No", 28f, yPos + 12f, tableHeaderPaint)
                canvas.drawText("Waktu", 46f, yPos + 12f, tableHeaderPaint)
                canvas.drawText("TD (mmHg)", 116f, yPos + 12f, tableHeaderPaint)
                canvas.drawText("Gula (mg/dL)", 168f, yPos + 12f, tableHeaderPaint)
                canvas.drawText("Asam Urat", 232f, yPos + 12f, tableHeaderPaint)
                canvas.drawText("Kolesterol", 280f, yPos + 12f, tableHeaderPaint)
                canvas.drawText("Trigliserida", 328f, yPos + 12f, tableHeaderPaint)
                canvas.drawText("Ureum", 378f, yPos + 12f, tableHeaderPaint)
                canvas.drawText("Kreatinin", 412f, yPos + 12f, tableHeaderPaint)
                canvas.drawText("FibroScan", 454f, yPos + 12f, tableHeaderPaint)
                canvas.drawText("Catatan/Status", 500f, yPos + 12f, tableHeaderPaint)"""

replacement1 = """                canvas.drawText("No", 26f, yPos + 12f, tableHeaderPaint)
                canvas.drawText("Waktu", 40f, yPos + 12f, tableHeaderPaint)
                canvas.drawText("TD(mmHg)", 100f, yPos + 12f, tableHeaderPaint)
                canvas.drawText("Gula", 145f, yPos + 12f, tableHeaderPaint)
                canvas.drawText("A.Urat", 180f, yPos + 12f, tableHeaderPaint)
                canvas.drawText("Kol/TG", 215f, yPos + 12f, tableHeaderPaint)
                canvas.drawText("HDL/LDL", 260f, yPos + 12f, tableHeaderPaint)
                canvas.drawText("Ur/Cr", 310f, yPos + 12f, tableHeaderPaint)
                canvas.drawText("SGOT/PT", 350f, yPos + 12f, tableHeaderPaint)
                canvas.drawText("FScan", 400f, yPos + 12f, tableHeaderPaint)
                canvas.drawText("Catatan", 440f, yPos + 12f, tableHeaderPaint)"""
content = content.replace(part1, replacement1)


part2 = """                canvas.drawText(numStr, 28f, textY, normalTextPaint)
                canvas.drawText(dateStr, 46f, textY, smallTextPaint)
                canvas.drawText(bpStr, 116f, textY, getTextPaint(isBpAbnormal))
                canvas.drawText(gluStr, 168f, textY, getTextPaint(isGluAbnormal))
                canvas.drawText(uricStr, 232f, textY, getTextPaint(isUricAbnormal))
                canvas.drawText(cholStr, 280f, textY, getTextPaint(isCholAbnormal))
                canvas.drawText(trigStr, 328f, textY, getTextPaint(isTrigAbnormal))
                canvas.drawText(ureumStr, 378f, textY, getTextPaint(isUreumAbnormal))
                canvas.drawText(creatStr, 412f, textY, getTextPaint(isCreatAbnormal))
                canvas.drawText(fibroStr, 454f, textY, getTextPaint(isFibroAbnormal))"""

replacement2 = """                val kolTgStr = "${record.totalCholesterol ?: "-"}/${record.triglycerides ?: "-"}"
                val hdlLdlStr = "${record.hdl ?: "-"}/${record.ldl ?: "-"}"
                val urCrStr = "${record.ureumBun ?: "-"}/${record.creatinine ?: "-"}"
                val sgotSgptStr = "${record.sgot ?: "-"}/${record.sgpt ?: "-"}"

                canvas.drawText(numStr, 26f, textY, normalTextPaint)
                canvas.drawText(dateStr, 40f, textY, smallTextPaint)
                canvas.drawText(bpStr, 100f, textY, getTextPaint(isBpAbnormal))
                canvas.drawText(gluStr, 145f, textY, getTextPaint(isGluAbnormal))
                canvas.drawText(uricStr, 180f, textY, getTextPaint(isUricAbnormal))
                canvas.drawText(kolTgStr, 215f, textY, getTextPaint(isCholAbnormal || isTrigAbnormal))
                canvas.drawText(hdlLdlStr, 260f, textY, getTextPaint(
                    eval.evaluations.find { it.parameterType.name == "HDL" }?.isAbnormal == true || 
                    eval.evaluations.find { it.parameterType.name == "LDL" }?.isAbnormal == true))
                canvas.drawText(urCrStr, 310f, textY, getTextPaint(isUreumAbnormal || isCreatAbnormal))
                canvas.drawText(sgotSgptStr, 350f, textY, getTextPaint(
                    eval.evaluations.find { it.parameterType.name == "SGOT" }?.isAbnormal == true || 
                    eval.evaluations.find { it.parameterType.name == "SGPT" }?.isAbnormal == true))
                canvas.drawText(fibroStr, 400f, textY, getTextPaint(isFibroAbnormal))"""

content = content.replace(part2, replacement2)

part3 = """                val notesText = if (record.notes.isNotBlank()) record.notes else "Status: ${eval.overallStatus.name}"
                if (notesText.length > 25) {
                    val split1 = notesText.substring(0, 25)
                    val split2 = notesText.substring(25, notesText.length.coerceAtMost(50))
                    canvas.drawText(split1, 500f, textY - 4f, smallTextPaint)
                    canvas.drawText(split2 + if (notesText.length > 50) "..." else "", 500f, textY + 6f, smallTextPaint)
                } else {
                    canvas.drawText(notesText, 500f, textY, smallTextPaint)
                }"""

replacement3 = """                val notesText = if (record.notes.isNotBlank()) record.notes else "Status: ${eval.overallStatus.name}"
                if (notesText.length > 35) {
                    val split1 = notesText.substring(0, 35)
                    val split2 = notesText.substring(35, notesText.length.coerceAtMost(70))
                    canvas.drawText(split1, 440f, textY - 4f, smallTextPaint)
                    canvas.drawText(split2 + if (notesText.length > 70) "..." else "", 440f, textY + 6f, smallTextPaint)
                } else {
                    canvas.drawText(notesText, 440f, textY, smallTextPaint)
                }"""

content = content.replace(part3, replacement3)

with open("app/src/main/java/com/example/util/PdfExportHelper.kt", "w") as f:
    f.write(content)
