package com.sample.todoapp.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sample.todoapp.data.entities.Item
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CategoryViewModel(private val repository: CategoryRepo) : ViewModel() {
    fun insertData(itemName: String, itemDes: String, itemPriority: String, itemDt: String, completionStatus: String) {
        val item = Item(itemName, itemDes, itemPriority, itemDt, "P", completionStatus = completionStatus)
        viewModelScope.launch(Dispatchers.IO) {
            repository.insert(item)
        }
    }
}
