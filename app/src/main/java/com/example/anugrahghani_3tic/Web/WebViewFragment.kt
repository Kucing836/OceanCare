package com.example.anugrahghani_3tic.Web

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import com.example.anugrahghani_3tic.Home.HomeFragment
import com.example.anugrahghani_3tic.MainActivity
import com.example.anugrahghani_3tic.databinding.FragmentWebViewBinding

/**
- Halaman WebView: menampilkan situs informasi pelestarian laut di dalam aplikasi.
- Dibuka dari ikon paling kanan pada bilah navigasi bawah.
 */
class WebViewFragment : Fragment() {

    companion object {
        // Ganti alamat ini jika ingin menampilkan situs lain
        const val URL_AWAL = "https://www.wwf.id"
    }

    private var _binding: FragmentWebViewBinding? = null
    private val binding get() = _binding!!

    // Tombol Back HP: mundur di riwayat web dulu; jika sudah di halaman awal, kembali ke Home
    private val backCallback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() = kembali()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWebViewBinding.inflate(inflater, container, false)
        return binding.root
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, backCallback)

        binding.webView.settings.javaScriptEnabled = true   // dibutuhkan banyak situs modern
        binding.webView.settings.domStorageEnabled = true

        // Link tetap dibuka di dalam WebView, tidak melompat ke browser
        binding.webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest) = false

            override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
                binding.tvError.visibility = View.GONE
                binding.progressWeb.visibility = View.VISIBLE
            }

            override fun onPageFinished(view: WebView, url: String?) {
                binding.progressWeb.visibility = View.GONE
            }

            override fun onReceivedError(
                view: WebView, request: WebResourceRequest, error: WebResourceError
            ) {
                // Hanya halaman utama yang dianggap gagal, bukan gambar/skrip di dalamnya
                if (request.isForMainFrame) binding.tvError.visibility = View.VISIBLE
            }
        }

        binding.webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView, newProgress: Int) {
                binding.progressWeb.progress = newProgress
            }
        }

        binding.btnBack.setOnClickListener { kembali() }
        binding.btnMuatUlang.setOnClickListener {
            binding.tvError.visibility = View.GONE
            // Jika halaman awal gagal, webView.url masih null, maka muat alamat awal
            if (binding.webView.url == null) binding.webView.loadUrl(URL_AWAL) else binding.webView.reload()
        }

        if (savedInstanceState == null) binding.webView.loadUrl(URL_AWAL)
        else binding.webView.restoreState(savedInstanceState)
    }

    private fun kembali() {
        if (_binding != null && binding.webView.canGoBack()) {
            binding.webView.goBack()
        } else {
            (requireActivity() as MainActivity).tampilkanFragment(HomeFragment())
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        _binding?.webView?.saveState(outState)
    }

    override fun onPause() {
        super.onPause()
        _binding?.webView?.onPause()
    }

    override fun onResume() {
        super.onResume()
        _binding?.webView?.onResume()
    }

    override fun onDestroyView() {
        // Bebaskan WebView agar tidak bocor memori
        binding.webView.stopLoading()
        (binding.webView.parent as? ViewGroup)?.removeView(binding.webView)
        binding.webView.destroy()
        super.onDestroyView()
        _binding = null
    }
}