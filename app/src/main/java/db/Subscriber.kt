package db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subscriber_data_table")
data class Subscriber(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "sunscriber_id")
    val id : Int,
    @ColumnInfo(name = "sunscriber_name")
    var name : String,
    @ColumnInfo(name = "sunscriber_email")
    var email : String
)
