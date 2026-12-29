package com.sample.todoapp.category

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.sample.todoapp.R
import com.sample.todoapp.common.Utility
import com.sample.todoapp.data.TaskDatabase
import com.sample.todoapp.databinding.FragmentCategoryBinding
import java.util.Calendar

class CategoryFragment : Fragment() {

    private var _binding: FragmentCategoryBinding? = null
    private val binding get() = _binding!!
    private lateinit var categoryViewModel: CategoryViewModel
    var taskPrio : String = ""
    var assgnDate : String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        _binding = FragmentCategoryBinding.inflate(inflater, container, false)
        val itemDao = TaskDatabase.getInstance(requireContext()).itemDao()
        val repository = CategoryRepo(itemDao)
        categoryViewModel = CategoryViewModelFact(repository).create(CategoryViewModel::class.java)

        binding.catToolbar.setOnMenuItemClickListener {
            when (it.itemId) {
                R.id.mnuReport -> {
                    Toast.makeText(context, "Report", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.mnuLogout -> {
                    Utility().clearUserLoginData(requireContext())
                    true
                }
                else -> false
            }
        }

        binding.radioGroup1.setOnCheckedChangeListener(
            RadioGroup.OnCheckedChangeListener { group, checkedId ->
                if(checkedId == R.id.radioButton1) {
                    taskPrio = "L"
                } else if(checkedId == R.id.radioButton2) {
                    taskPrio = "M"
                } else {
                    taskPrio = "H"
                }
            })

        binding.dtSelect.setOnClickListener{
            var c = Calendar.getInstance()
            var year : Int = c.get(Calendar.YEAR)
            var month : Int = c.get(Calendar.MONTH)
            var day : Int = c.get(Calendar.DAY_OF_MONTH)

                context?.let { it1 ->
                    DatePickerDialog(it1, DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
                        binding.taskDt.setText("" + dayOfMonth + " - " + (Integer.valueOf(monthOfYear) + 1) + " - " + year)
                        assgnDate = binding.taskDt.text.toString()
                    }, year, month, day).show()
                }
        }

        binding.btnSave.setOnClickListener {
            saveItemInfo()
        }

        return binding.root
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.item_menu, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }


    private fun saveItemInfo() {

        val taskName = binding.taskNameNew.text.toString().trim()
        val taskDescription = binding.taskDespNew.text.toString().trim()

        if (taskName.isEmpty() ||
            taskDescription.isEmpty() ||
            assgnDate.isEmpty() ||
            taskPrio.isEmpty()
        ) {
            Toast.makeText(
                context,
                "Enter all details",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Every newly created task starts as Pending
        val completionStatus = "P"

        categoryViewModel.insertData(
            taskName,
            taskDescription,
            taskPrio,
            assgnDate,
            completionStatus
        )

        Toast.makeText(
            context,
            "Task saved",
            Toast.LENGTH_SHORT
        ).show()

        binding.taskNameNew.text?.clear()
        binding.taskDespNew.text?.clear()
        binding.radioGroup1.clearCheck()
        binding.taskDt!!.text = ""

        taskPrio = ""
        assgnDate = ""
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}