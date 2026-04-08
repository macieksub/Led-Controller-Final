package pl.ledcontroller.data.mapper

import pl.ledcontroller.data.entity.ButtonEntity
import pl.ledcontroller.data.entity.LedStripEntity
import pl.ledcontroller.hardware.Button
import pl.ledcontroller.led.LedStrip

fun LedStrip.toEntity(): LedStripEntity {
    return LedStripEntity(
        id = id,
        name = name,
        ledType = ledType,
        dataPin = dataPin,
        ledOrder = ledOrder,
        numberOfTotalLeds = numberOfTotalLeds,
        numberOfActiveLeds = numberOfActiveLeds,
        hsvColor = hsvColor,
    )
}

fun LedStripEntity.toDomainModel(): LedStrip {
    return LedStrip(
        id = id,
        name = name,
        ledType = ledType,
        dataPin = dataPin,
        ledOrder = ledOrder,
        numberOfTotalLeds = numberOfTotalLeds,
        numberOfActiveLeds = numberOfActiveLeds,
        hsvColor = hsvColor,
    )
}

fun Button.toEntity(): ButtonEntity {
    return ButtonEntity(
        id = id,
        name = name,
        dataPin = dataPin,
        ledIdList = ledIdList,
        type = type,
        time = time,
        action = action,
        animation = animation,
        color = color
    )
}

fun ButtonEntity.toDomainModel(): Button {
    return Button(
        id = id,
        name = name,
        dataPin = dataPin,
        ledIdList = ledIdList,
        type = type,
        time = time,
        action = action,
        animation = animation,
        color = color
    )
}