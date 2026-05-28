package com.example.t30_view.ui.ftp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.t30_view.databinding.FragmentFtpBinding
import com.example.t30_view.databinding.ItemFtpBinding

class FtpFragment : Fragment() {

    private var _binding: FragmentFtpBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val ftpViewModel = ViewModelProvider(this).get(FtpViewModel::class.java)
        _binding = FragmentFtpBinding.inflate(inflater, container, false)

        val adapter = FtpAdapter { item -> ftpViewModel.navigateTo(item.name) }
        binding.recyclerviewFtp.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerviewFtp.adapter = adapter

        ftpViewModel.items.observe(viewLifecycleOwner) { items ->
            adapter.submitList(items)
        }

        ftpViewModel.currentPath.observe(viewLifecycleOwner) { path ->
            binding.textFtpPath.text = "ftp://192.168.1.40:2121$path"
        }

        ftpViewModel.error.observe(viewLifecycleOwner) { error ->
            binding.textFtpError.visibility = if (error != null) View.VISIBLE else View.GONE
            binding.textFtpError.text = error ?: ""
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    class FtpAdapter(private val onItemClick: (FtpItem) -> Unit) :
        ListAdapter<FtpItem, FtpAdapter.ViewHolder>(object : DiffUtil.ItemCallback<FtpItem>() {
            override fun areItemsTheSame(old: FtpItem, new: FtpItem) = old.name == new.name
            override fun areContentsTheSame(old: FtpItem, new: FtpItem) = old == new
        }) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemFtpBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.bind(getItem(position))
        }

        inner class ViewHolder(private val binding: ItemFtpBinding) :
            RecyclerView.ViewHolder(binding.root) {

            fun bind(item: FtpItem) {
                val prefix = if (item.name == "..") "[UP] " else if (item.isDirectory) "[DIR] " else "[FILE]"
                binding.textItemName.text = "$prefix${item.name}"
                binding.textItemInfo.text = if (item.isDirectory) "" else formatSize(item.size)
                binding.root.setOnClickListener { onItemClick(item) }
            }

            private fun formatSize(bytes: Long): String {
                return when {
                    bytes < 1024 -> "$bytes B"
                    bytes < 1024 * 1024 -> "${bytes / 1024} KB"
                    else -> "${bytes / (1024 * 1024)} MB"
                }
            }
        }
    }
}
