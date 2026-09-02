import sys

with open("app/src/main/java/com/example/data/model/HealthEnums.kt", "r") as f:
    content = f.read()

part1 = """    BLOOD_PRESSURE(
        title = "Tekanan Darah",
        unit = "mmHg",
        normalRangeLabel = "Sistolik <120 & Diastolik <80",
        iconName = "favorite"
    ),"""
replacement1 = """    BLOOD_PRESSURE(
        title = "Tekanan Darah",
        unit = "mmHg",
        normalRangeLabel = "Sistolik <120 & Diastolik <80",
        iconName = "favorite"
    ),
    HEART_RATE(
        title = "Detak Jantung",
        unit = "bpm",
        normalRangeLabel = "60 - 100 bpm",
        iconName = "monitor_heart"
    ),"""

content = content.replace(part1, replacement1)

with open("app/src/main/java/com/example/data/model/HealthEnums.kt", "w") as f:
    f.write(content)
