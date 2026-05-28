package com.example.t30_view.ui.webview

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.WebViewClient
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.t30_view.R
import com.example.t30_view.databinding.FragmentWebviewBinding
import com.google.android.material.appbar.AppBarLayout

class WebViewFragment : Fragment() {

    private var _binding: FragmentWebviewBinding? = null
    private val binding get() = _binding!!

    private var appBarLayout: AppBarLayout? = null
    private var toolbarVisible = false
    private var isAtPageTop = true
    private var touchStartY = 0f
    private val autoHideHandler = Handler(Looper.getMainLooper())
    private val autoHideRunnable = Runnable { hideToolbar() }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val webViewViewModel = ViewModelProvider(this).get(WebViewViewModel::class.java)
        _binding = FragmentWebviewBinding.inflate(inflater, container, false)

        appBarLayout = requireActivity().findViewById(R.id.app_bar_layout)

        binding.webviewMain.apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            webViewClient = WebViewClient()
            loadUrl(webViewViewModel.defaultUrl)

            // Track whether the page is scrolled to the top
            setOnScrollChangeListener { _, _, scrollY, _, oldScrollY ->
                isAtPageTop = scrollY == 0
            }

            // Detect pull-down gesture at the top of the page
            setOnTouchListener { _, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        touchStartY = event.y
                    }
                    MotionEvent.ACTION_MOVE -> {
                        if (isAtPageTop && event.y - touchStartY > 80f) {
                            showToolbar()
                        }
                    }
                }
                false // don't consume — let WebView handle it
            }
        }

        return binding.root
    }

    override fun onResume() {
        super.onResume()
        hideToolbar()
    }

    override fun onStop() {
        super.onStop()
        // Restore toolbar for other fragments
        showToolbar()
        autoHideHandler.removeCallbacks(autoHideRunnable)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        autoHideHandler.removeCallbacks(autoHideRunnable)
        _binding = null
    }

    private fun showToolbar() {
        appBarLayout?.setExpanded(true, true)
        toolbarVisible = true
        autoHideHandler.removeCallbacks(autoHideRunnable)
        autoHideHandler.postDelayed(autoHideRunnable, 3000)
    }

    private fun hideToolbar() {
        appBarLayout?.setExpanded(false, true)
        toolbarVisible = false
        autoHideHandler.removeCallbacks(autoHideRunnable)
    }
}
