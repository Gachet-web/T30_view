package com.example.t30_view.ui.ftp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import org.apache.commons.net.ftp.FTPClient
import org.apache.commons.net.ftp.FTPFile
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.concurrent.thread

class FtpViewModel : ViewModel() {

    private val _items = MutableLiveData<List<FtpItem>>()
    val items: LiveData<List<FtpItem>> = _items

    private val _currentPath = MutableLiveData("/")
    val currentPath: LiveData<String> = _currentPath

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private var ftpClient: FTPClient? = null

    init {
        connect()
    }

    fun connect() {
        thread {
            try {
                val client = FTPClient()
                client.connect("192.168.1.40", 2121)
                client.login("anonymous", "")
                client.enterLocalPassiveMode()
                ftpClient = client
                listFiles("/")
            } catch (e: Exception) {
                _error.postValue("连接失败: ${e.message}")
            }
        }
    }

    fun listFiles(path: String) {
        thread {
            try {
                val client = ftpClient ?: return@thread
                val files: Array<FTPFile> = client.listFiles(path) ?: emptyArray()
                val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

                val itemList = mutableListOf<FtpItem>()

                // Add parent directory if not root
                if (path != "/") {
                    itemList.add(FtpItem("..", true, 0, ""))
                }

                for (file in files) {
                    itemList.add(
                        FtpItem(
                            name = file.name,
                            isDirectory = file.isDirectory,
                            size = file.size,
                            timestamp = if (file.timestamp != null)
                                dateFormat.format(file.timestamp.time) else ""
                        )
                    )
                }

                _currentPath.postValue(path)
                _items.postValue(itemList)
                _error.postValue(null)
            } catch (e: Exception) {
                _error.postValue("列出文件失败: ${e.message}")
            }
        }
    }

    fun navigateTo(name: String) {
        val current = _currentPath.value ?: "/"
        val newPath = when {
            name == ".." -> {
                val parent = current.removeSuffix("/").substringBeforeLast("/")
                if (parent.isEmpty()) "/" else parent
            }
            current == "/" -> "/$name"
            else -> "$current/$name"
        }
        listFiles(newPath)
    }

    override fun onCleared() {
        super.onCleared()
        thread {
            try {
                ftpClient?.disconnect()
            } catch (_: Exception) {}
        }
    }
}
