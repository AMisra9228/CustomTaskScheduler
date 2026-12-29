package com.sample.todoapp.account

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sample.todoapp.data.entities.Info
import com.sample.todoapp.login_registration.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AccountViewModel(private val repository: AccountRepository) : ViewModel() {

    fun getUserData(): LiveData<User> = repository.getUser()

    fun insertData(userName: String, userMail: String) {
        val info = Info(userName, userMail)
        viewModelScope.launch(Dispatchers.IO) {
            repository.insert(info)
        }
    }

    fun saveOrUpdateUser(user: User) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveOrUpdateUser(user)
        }
    }
}
