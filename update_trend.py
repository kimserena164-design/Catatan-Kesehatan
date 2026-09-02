import sys

with open("app/src/main/java/com/example/ui/screens/TrendChartScreen.kt", "r") as f:
    content = f.read()

part1 = """    val dataPoints: List<ChartPoint> = remember(records, selectedParam) {
        val sorted = records.sortedBy { it.timestamp }
        when (selectedParam) {"""

replacement1 = """    var bloodGlucoseFilter by remember { mutableStateOf("ALL") } // ALL, FASTING, RANDOM

    val dataPoints: List<ChartPoint> = remember(records, selectedParam, bloodGlucoseFilter) {
        val sorted = records.sortedBy { it.timestamp }
        when (selectedParam) {"""

content = content.replace(part1, replacement1)

part2 = """            HealthParameterType.BLOOD_GLUCOSE -> {
                sorted.filter { it.bloodGlucose != null }.map {
                    val eval = HealthEvaluationHelper.evaluateBloodGlucose(it.bloodGlucose, it.bloodGlucoseType)
                    ChartPoint(
                        timestamp = it.timestamp,
                        value = it.bloodGlucose!!,
                        label = "${it.bloodGlucose} mg/dL (${if (it.bloodGlucoseType == "FASTING") "Puasa" else "Sewaktu"})",
                        isAbnormal = eval?.isAbnormal ?: false
                    )
                }
            }"""

replacement2 = """            HealthParameterType.BLOOD_GLUCOSE -> {
                sorted.filter { it.bloodGlucose != null }
                    .filter { 
                        if (bloodGlucoseFilter == "ALL") true 
                        else if (bloodGlucoseFilter == "FASTING") it.bloodGlucoseType == "FASTING"
                        else it.bloodGlucoseType == "RANDOM"
                    }
                    .map {
                        val eval = HealthEvaluationHelper.evaluateBloodGlucose(it.bloodGlucose, it.bloodGlucoseType)
                        ChartPoint(
                            timestamp = it.timestamp,
                            value = it.bloodGlucose!!,
                            label = "${it.bloodGlucose} mg/dL (${if (it.bloodGlucoseType == "FASTING") "Puasa" else "Sewaktu"})",
                            isAbnormal = eval?.isAbnormal ?: false
                        )
                    }
            }"""

content = content.replace(part2, replacement2)

part3 = """            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HealthParameterType.values().forEach { param ->
                    FilterChip(
                        selected = selectedParam == param,
                        onClick = {
                            onSelectParam(param)
                        },
                        label = { Text(param.title, fontSize = 12.sp, fontWeight = if (selectedParam == param) FontWeight.Bold else FontWeight.Medium) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("filter_chip_${param.name.lowercase()}")
                    )
                }
            }
        }"""

replacement3 = """            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HealthParameterType.values().forEach { param ->
                    FilterChip(
                        selected = selectedParam == param,
                        onClick = {
                            onSelectParam(param)
                        },
                        label = { Text(param.title, fontSize = 12.sp, fontWeight = if (selectedParam == param) FontWeight.Bold else FontWeight.Medium) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("filter_chip_${param.name.lowercase()}")
                    )
                }
            }
            
            if (selectedParam == HealthParameterType.BLOOD_GLUCOSE) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = bloodGlucoseFilter == "ALL",
                        onClick = { bloodGlucoseFilter = "ALL" },
                        label = { Text("Semua Gula Darah", fontSize = 11.sp) }
                    )
                    FilterChip(
                        selected = bloodGlucoseFilter == "FASTING",
                        onClick = { bloodGlucoseFilter = "FASTING" },
                        label = { Text("Hanya Puasa", fontSize = 11.sp) }
                    )
                    FilterChip(
                        selected = bloodGlucoseFilter == "RANDOM",
                        onClick = { bloodGlucoseFilter = "RANDOM" },
                        label = { Text("Hanya Sewaktu", fontSize = 11.sp) }
                    )
                }
            }
        }"""

content = content.replace(part3, replacement3)

with open("app/src/main/java/com/example/ui/screens/TrendChartScreen.kt", "w") as f:
    f.write(content)
