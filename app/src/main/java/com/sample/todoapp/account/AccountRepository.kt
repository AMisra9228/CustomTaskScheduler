package com.sample.todoapp.account

import androidx.lifecycle.LiveData
import com.sample.todoapp.data.dao.AccountDao
import com.sample.todoapp.data.entities.Info
import com.sample.todoapp.login_registration.User

class AccountRepository(private val accountDao: AccountDao) {

    suspend fun insert(accinfo: Info) {
        accountDao.insertAccount(accinfo)
    }

    fun getUser(): LiveData<User> {
        return accountDao.getUser()
    }

    suspend fun saveOrUpdateUser(user: User) {
        accountDao.insertOrUpdateUser(user)
    }
}
