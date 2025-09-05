package db

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface SubscriberDAO {
    @Insert
    suspend fun insertSubscriber(subscriber: Subscriber): Long  // It returns new row id. we can write different versions of insert funcion

    @Update
    suspend fun updateSubscriber(subscriber: Subscriber): Int // returns int indicating row no updated

    @Delete
    suspend fun deleteSubscriber(subscriber: Subscriber): Int // indicating no of row removed. It can also have different versions

    @Query("DELETE FROM subscriber_data_table")
    suspend fun deleteAll(): Int //indicating no of rows deleted\

    @Query("SELECT * FROM subscriber_data_table")
    fun getAllSubscribers(): LiveData<List<Subscriber>>
}

