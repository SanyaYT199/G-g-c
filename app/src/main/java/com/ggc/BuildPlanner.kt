
package com.ggc

data class PlannedBlock(
    val index: Int,
    val stage: String,
    val step: Int
)

class BuildPlanner {

    private val stages = listOf(
        "Фундамент",
        "Стены",
        "Дополнительные элементы",
        "Крыша",
        "Детали"
    )

    private var blockOrder = (0..39).shuffled()
    private var position = 0
    private var totalSteps = 0

    fun nextBlock(): PlannedBlock {
        if (position >= blockOrder.size) {
            blockOrder = (0..39).shuffled()
            position = 0
        }

        val index = blockOrder[position]
        position++
        totalSteps++

        val stageIndex = ((totalSteps - 1) / 8) % stages.size

        return PlannedBlock(
            index = index,
            stage = stages[stageIndex],
            step = totalSteps
        )
    }

    fun reset() {
        blockOrder = (0..39).shuffled()
        position = 0
        totalSteps = 0
    }
}
