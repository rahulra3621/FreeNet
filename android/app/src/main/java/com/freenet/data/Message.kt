package com.freenet.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val senderDeviceName: String? = null,
    val senderDeviceAddress: String? = null,
    val isReceived: Boolean = false
)

