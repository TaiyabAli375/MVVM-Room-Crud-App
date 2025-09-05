package com.myexample.roomdemo

open class Event<out T>(private  val content: T) {
    var hasBeenHandeled = false
        private set
    fun getContentIfNotHandled(): T?{
        return if(hasBeenHandeled){
            null
        } else{
            hasBeenHandeled = true
            content
        }
    }
}