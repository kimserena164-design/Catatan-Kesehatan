import sys

with open("app/src/main/java/com/example/ui/components/InputRecordDialog.kt", "r") as f:
    content = f.read()

part1 = """                                    val record = (initialRecord ?: HealthRecord()).copy(
                                        systolic = systolicText.toIntOrNull(),
                                        diastolic = diastolicText.toIntOrNull(),"""
replacement1 = """                                    val record = (initialRecord ?: HealthRecord()).copy(
                                        systolic = systolicText.toIntOrNull(),
                                        diastolic = diastolicText.toIntOrNull(),
                                        heartRate = heartRateText.toIntOrNull(),"""
content = content.replace(part1, replacement1)

with open("app/src/main/java/com/example/ui/components/InputRecordDialog.kt", "w") as f:
    f.write(content)
