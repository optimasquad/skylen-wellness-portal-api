package com.skylen.wellness.portal

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
class SkylenWellnessPortalApplication

fun main(args: Array<String>) {
    runApplication<SkylenWellnessPortalApplication>(*args)
}
