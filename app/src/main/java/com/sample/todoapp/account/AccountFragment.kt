package com.sample.todoapp.account

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.annotation.RequiresPermission
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.sample.todoapp.R
import com.sample.todoapp.common.Utility
import com.sample.todoapp.data.TaskDatabase
import com.sample.todoapp.databinding.FragAccBinding
import com.sample.todoapp.login_registration.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.commons.net.ntp.NTPUDPClient
import java.io.File
import java.io.IOException
import java.net.InetAddress
import java.util.Date

class AccountFragment : Fragment() {

    private var _binding: FragAccBinding? = null
    private val binding get() = _binding!!
    private lateinit var accountViewModel: AccountViewModel
    private var currentUser: User? = null

    val TIME_SERVER: String = "time-a.nist.gov"

    private lateinit var bluetoothAdapter: BluetoothAdapter
    private lateinit var deviceList: ArrayList<String>
    private lateinit var arrayAdapter: ArrayAdapter<String>

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (BluetoothDevice.ACTION_FOUND == intent?.action) {
                val device =
                    intent.getParcelableExtra<BluetoothDevice>(BluetoothDevice.EXTRA_DEVICE)

                Log.d("BT_SCAN", "Device detected = ${device?.address}")

                device?.let {
                    @SuppressLint("MissingPermission")
                    val name = if (hasBluetoothConnectPermission()) {
                        it.name ?: "Unknown"
                    } else {
                        "Permission Required"
                    }
                    val info = "$name - ${it.address}"

                    if (!deviceList.contains(info)) {
                        deviceList.add(info)
                        arrayAdapter.notifyDataSetChanged()
                    }
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragAccBinding.inflate(inflater, container, false)

        val accDao = TaskDatabase.getInstance(requireContext()).accountDao()
        val repository = AccountRepository(accDao)
        accountViewModel = AccountViewModelFactory(repository).create(AccountViewModel::class.java)

        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
        deviceList = ArrayList()

        arrayAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_list_item_1,
            deviceList
        )

        loadSavedUserInfo()

        accountViewModel.getUserData().observe(viewLifecycleOwner) { user ->
            if (user != null) {
                currentUser = user
                binding.userName.text = user.userName
                binding.userMail.text = user.email ?: ""
            }
        }

        binding.txtUpdateProfile.setOnClickListener {
            findNavController().navigate(R.id.action_accountFragment_to_updateProfileFragment)
        }

        binding.btnEditProfile.setOnClickListener {
            findNavController().navigate(R.id.action_accountFragment_to_updateProfileFragment)
        }

        binding.btnSignOut.setOnClickListener {
            Utility().clearUserLoginData(requireContext())
        }

        return binding.root
    }

    override fun onResume() {
        super.onResume()
        loadSavedUserInfo()
    }

    private fun loadSavedUserInfo() {
        val prefs = requireContext().getSharedPreferences("UserLog", Context.MODE_PRIVATE)
        val savedName = prefs.getString("user_name", null)
        val savedEmail = prefs.getString("user_email", null)
        val savedPhone = prefs.getString("user_phone", null)
        val savedDesignation = prefs.getString("user_designation", null)
        val savedAvatarPath = prefs.getString("user_avatar_path", null)

        if (!savedName.isNullOrEmpty()) {
            binding.userName.text = savedName
        }
        if (!savedEmail.isNullOrEmpty()) {
            binding.userMail.text = savedEmail
        }
        if (!savedPhone.isNullOrEmpty()) {
            binding.userPhone.text = savedPhone
        }
        if (!savedDesignation.isNullOrEmpty()) {
            binding.userDesignation.text = savedDesignation
        }
        if (!savedAvatarPath.isNullOrEmpty()) {
            val file = File(savedAvatarPath)
            if (file.exists()) {
                val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                binding.profileImage.setImageBitmap(bitmap)
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.item_menu, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }

    @Throws(IOException::class)
    suspend fun printTimes() {
        try {
            val timeClient = NTPUDPClient()
            val inetAddress = InetAddress.getByName(TIME_SERVER)
            val timeInfo = timeClient.getTime(inetAddress)
            val returnTime = timeInfo.message.transmitTimeStamp.time

            val time = Date(returnTime)
            withContext(Dispatchers.Main) {
                Log.e("getCurrentNetworkTime", "Time from $TIME_SERVER: $time")
                Log.e("Local time", "Current time: " + Date(System.currentTimeMillis()))
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Log.e("Error", "Error: ${e.message}")
            }
        }
    }

    private fun hasBluetoothPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    private fun hasBluetoothConnectPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    private fun checkPermissionAndScan() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.BLUETOOTH_SCAN
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(
                    Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.BLUETOOTH_CONNECT
                ),
                101
            )
        } else {
            startScan()
        }
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_SCAN)
    private fun startScan() {
        if (!hasAllPermissions()) {
            requestPermissions(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                    arrayOf(
                        Manifest.permission.BLUETOOTH_SCAN,
                        Manifest.permission.BLUETOOTH_CONNECT
                    )
                else
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                101
            )
            return
        }

        if (!bluetoothAdapter.isEnabled) {
            startActivity(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
            return
        }

        if (bluetoothAdapter.isDiscovering) {
            bluetoothAdapter.cancelDiscovery()
        }

        deviceList.clear()

        requireContext().registerReceiver(
            receiver,
            IntentFilter(BluetoothDevice.ACTION_FOUND)
        )

        val started = bluetoothAdapter.startDiscovery()
        Log.d("BT", "Discovery started: $started")
    }

    private fun hasAllPermissions(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.BLUETOOTH_SCAN
            ) == PackageManager.PERMISSION_GRANTED &&
                    ActivityCompat.checkSelfPermission(
                        requireContext(),
                        Manifest.permission.BLUETOOTH_CONNECT
                    ) == PackageManager.PERMISSION_GRANTED
        } else {
            ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        try {
            requireContext().unregisterReceiver(receiver)
        } catch (_: Exception) { }
        _binding = null
    }
}
