package com.sample.todoapp.account

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.edit
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.sample.todoapp.data.TaskDatabase
import com.sample.todoapp.databinding.FragmentUpdateProfileBinding
import com.sample.todoapp.login_registration.User
import java.io.File
import java.io.FileOutputStream

class UpdateProfileFragment : Fragment() {

    private var _binding: FragmentUpdateProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var accountViewModel: AccountViewModel
    private var currentUser: User? = null

    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
            if (bitmap != null) {
                binding.imgProfile.setImageBitmap(bitmap)
                saveBitmapToInternalStorage(bitmap)
                Toast.makeText(requireContext(), "Photo captured successfully!", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUpdateProfileBinding.inflate(inflater, container, false)

        val accDao = TaskDatabase.getInstance(requireContext()).accountDao()
        val repository = AccountRepository(accDao)
        accountViewModel = ViewModelProvider(this, AccountViewModelFactory(repository))[AccountViewModel::class.java]

        setupInitialData()
        setupListeners()

        return binding.root
    }

    private fun setupInitialData() {
        val prefs = requireContext().getSharedPreferences("UserLog", Context.MODE_PRIVATE)
        val savedName = prefs.getString("user_name", "")
        val savedEmail = prefs.getString("user_email", "")
        val savedPhone = prefs.getString("user_phone", "")
        val savedDesignation = prefs.getString("user_designation", "")
        val savedAvatarPath = prefs.getString("user_avatar_path", "")

        if (!savedName.isNullOrEmpty()) binding.edtFullName.setText(savedName)
        if (!savedEmail.isNullOrEmpty()) binding.edtEmail.setText(savedEmail)
        if (!savedPhone.isNullOrEmpty()) binding.edtPhone.setText(savedPhone)
        if (!savedDesignation.isNullOrEmpty()) binding.edtDesignation.setText(savedDesignation)

        if (!savedAvatarPath.isNullOrEmpty()) {
            val file = File(savedAvatarPath)
            if (file.exists()) {
                val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                binding.imgProfile.setImageBitmap(bitmap)
            }
        }

        accountViewModel.getUserData().observe(viewLifecycleOwner) { user ->
            if (user != null) {
                currentUser = user
                if (binding.edtFullName.text.isNullOrEmpty()) {
                    binding.edtFullName.setText(user.userName)
                }
                if (binding.edtEmail.text.isNullOrEmpty()) {
                    binding.edtEmail.setText(user.email ?: "")
                }
            }
        }
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnChangePhoto.setOnClickListener {
            cameraLauncher.launch(null)
        }

        binding.imgProfile.setOnClickListener {
            cameraLauncher.launch(null)
        }

        binding.btnSaveProfile.setOnClickListener {
            saveUserProfile()
        }
    }

    private fun saveBitmapToInternalStorage(bitmap: Bitmap): String? {
        return try {
            val file = File(requireContext().filesDir, "user_avatar.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            val path = file.absolutePath
            val prefs = requireContext().getSharedPreferences("UserLog", Context.MODE_PRIVATE)
            prefs.edit { putString("user_avatar_path", path) }
            path
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun saveUserProfile() {
        val newName = binding.edtFullName.text.toString().trim()
        val newEmail = binding.edtEmail.text.toString().trim()
        val newPhone = binding.edtPhone.text.toString().trim()
        val newDesignation = binding.edtDesignation.text.toString().trim()

        if (newName.isEmpty()) {
            Toast.makeText(requireContext(), "Please enter full name", Toast.LENGTH_SHORT).show()
            return
        }

        if (newEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(newEmail).matches()) {
            Toast.makeText(requireContext(), "Please enter a valid email address", Toast.LENGTH_SHORT).show()
            return
        }

        val prefs = requireContext().getSharedPreferences("UserLog", Context.MODE_PRIVATE)
        prefs.edit {
            putString("user_name", newName)
            putString("user_email", newEmail)
            putString("user_phone", newPhone)
            putString("user_designation", newDesignation)
        }

        val userToSave = User(
            id = currentUser?.id ?: 1,
            userName = newName,
            email = newEmail,
            password = currentUser?.password ?: "",
            created = currentUser?.created ?: System.currentTimeMillis().toString(),
            status = currentUser?.status ?: true
        )

        accountViewModel.saveOrUpdateUser(userToSave)

        Toast.makeText(requireContext(), "Profile updated successfully!", Toast.LENGTH_SHORT).show()
        findNavController().navigateUp()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
