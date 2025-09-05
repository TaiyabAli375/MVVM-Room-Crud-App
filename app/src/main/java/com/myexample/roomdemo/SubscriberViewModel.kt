package com.myexample.roomdemo

import android.util.Patterns
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import db.Subscriber
import db.SubscriberRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SubscriberViewModel(private val repository: SubscriberRepository) : ViewModel() {
    val subcribers = repository.subscribers
    private var isUpdateOrDelete = false
    private lateinit var subscriberToUpdateOrDelete : Subscriber
    val inputName = MutableLiveData<String>()
    val inputEmail = MutableLiveData<String>()

    val saveOrUpdateButton = MutableLiveData<String>()
    val clearAllOrDeleteButton = MutableLiveData<String>()

    private val statusMessage = MutableLiveData<Event<String>>()
    val message : LiveData<Event<String>>
        get() = statusMessage

    init {
        saveOrUpdateButton.value = "Save"
        clearAllOrDeleteButton.value = "Clear All"
    }

    fun saveOrUpdate() {
        if(inputName.value==null){
            statusMessage.value = Event("Please enter subscriber name")
        }else if(inputEmail.value==null){
            statusMessage.value = com.myexample.roomdemo.Event("Please enter subscriber email")
        }else if(!Patterns.EMAIL_ADDRESS.matcher(inputEmail.value!!).matches()){
            statusMessage.value = Event("Please enter a correct email address")
        }else{
        if (isUpdateOrDelete) {
            subscriberToUpdateOrDelete.name = inputName.value!!
            subscriberToUpdateOrDelete.email = inputEmail.value!!
            update(subscriberToUpdateOrDelete)
        } else {
            val name = inputName.value!!
            val email = inputEmail.value!!
            insert(Subscriber(0, name, email))
            inputName.value = ""
            inputEmail.value = ""
        }
      }
    }
    fun clearAllOrDelete(){
       if(isUpdateOrDelete){
           delete(subscriberToUpdateOrDelete)
       }else{ clearAll()
       }
    }

    fun insert(subscriber: Subscriber){
        viewModelScope.launch(Dispatchers.IO) {
            val newRowId = repository.insert(subscriber)
            withContext(Dispatchers.Main){
                if(newRowId>-1) {
                    statusMessage.value = Event("Subscriber Inserted Successfully! $newRowId")
                } else{
                    statusMessage.value = Event("Error Occured!")
                }
            }
        }
    }
    fun update(subscriber: Subscriber){
        viewModelScope.launch(Dispatchers.IO) {
            val numberOfRows = repository.update(subscriber)
            withContext(Dispatchers.Main){
                if(numberOfRows > 0) {
                    inputName.value = ""
                    inputEmail.value = ""
                    isUpdateOrDelete = false
                    saveOrUpdateButton.value = "Save"
                    clearAllOrDeleteButton.value = "Clear All"
                    statusMessage.value = Event("$numberOfRows Row Updated Successfully!")
                } else{
                    statusMessage.value = Event("Error Occured!")
                }
            }
        }
    }
    fun delete(subscriber: Subscriber){
        viewModelScope.launch(Dispatchers.IO) {
            val numberOfRowsDeleted = repository.delete(subscriber)
            withContext(Dispatchers.Main){
                if(numberOfRowsDeleted > 0) {
                    inputName.value = ""
                    inputEmail.value = ""
                    isUpdateOrDelete = false
                    saveOrUpdateButton.value = "Save"
                    clearAllOrDeleteButton.value = "Clear All"
                    statusMessage.value = Event("$numberOfRowsDeleted Row Deleted Successfully!")
                } else{
                    statusMessage.value = Event("Error Occured!")
                }
            }
        }
    }
    fun clearAll(){
        viewModelScope.launch(Dispatchers.IO) {
            val numberOfRowsDeleted = repository.deleteAll()
            withContext(Dispatchers.Main){
                if(numberOfRowsDeleted > 0) {
                    statusMessage.value = Event("$numberOfRowsDeleted  Deleted Successfully!")
                } else{
                    statusMessage.value = Event("Error Occured!")
                }
            }
        }
    }

    fun initUpdateAndDelete(subscriber: Subscriber){
        if(::subscriberToUpdateOrDelete.isInitialized && subscriberToUpdateOrDelete==subscriber){
            reset()
        }
        else {
            inputName.value = subscriber.name
            inputEmail.value = subscriber.email
            isUpdateOrDelete = true
            subscriberToUpdateOrDelete = subscriber
            saveOrUpdateButton.value = "Update"
            clearAllOrDeleteButton.value = "Delete"
        }
    }

    fun reset(){
        inputName.value = ""
        inputEmail.value = ""
        isUpdateOrDelete = false
        saveOrUpdateButton.value = "Save"
        clearAllOrDeleteButton.value = "Clear All"
        if (::subscriberToUpdateOrDelete.isInitialized) {
            subscriberToUpdateOrDelete = Subscriber(0, "", "")
        }
    }
}