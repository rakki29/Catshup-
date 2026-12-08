package com.catchup.app

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment

class SettingsFragment : Fragment() {

    private lateinit var tvCookieInfo: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val v = inflater.inflate(R.layout.fragment_settings, container, false)
        tvCookieInfo = v.findViewById(R.id.tvCookieInfo)
        val btnLogin: Button = v.findViewById(R.id.btnLoginAJ360)
        val btnClear: Button = v.findViewById(R.id.btnClearSession)

        btnLogin.setOnClickListener {
            startActivity(Intent(requireContext(), LoginActivity::class.java))
        }

        btnClear.setOnClickListener {
            CookieManager.getInstance().removeAllCookies {
                if (isAdded) {
                    updateInfo()
                    Toast.makeText(requireContext(), "تم مسح الجلسة المحفوظة", Toast.LENGTH_SHORT).show()
                }
            }
        }

        updateInfo()
        return v
    }

    override fun onResume() {
        super.onResume()
        updateInfo()
    }

    private fun updateInfo() {
        if (!isAdded) return
        tvCookieInfo.text = if (SessionStore.hasAJ360Cookies()) {
            "حالة الجزيرة 360: مسجل الدخول (Cookies محفوظة وجاهزة للتشغيل)."
        } else {
            "حالة الجزيرة 360: غير مسجل الدخول. اضغط الزر أدناه للدخول بحسابك."
        }
    }
}
