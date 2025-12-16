package com.example.screenrecorder.Utils.Dialogs

import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.graphics.drawable.toDrawable
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.Fragment
import com.example.screenrecorder.databinding.FragmentCountdownBinding


class CountdownFragment : DialogFragment() {

    private val TAG = "CountdownFragmentDebugging"
    private val binding by lazy { FragmentCountdownBinding.inflate(layoutInflater) }

    private var durationMillis: Long = 0L
    private var countDownTimer: CountDownTimer? = null

    var onCountdownFinished: (() -> Unit)? = null

    companion object {
        private const val ARG_DURATION = "arg_duration"

        fun newInstance(durationMillis: Long): CountdownFragment {
            return CountdownFragment().apply {
                arguments = Bundle().apply {
                    putLong(ARG_DURATION, durationMillis)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        durationMillis = arguments?.getLong(ARG_DURATION) ?: 0L
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        startCountdown()
    }

    private fun startCountdown() {
        if (durationMillis <= 0) return

        countDownTimer = object : CountDownTimer(durationMillis, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                val secondsLeft = (millisUntilFinished / 1000L).toInt()
                binding.countDownTextView.text = secondsLeft.toString()
            }

            override fun onFinish() {
                binding.countDownTextView.text = "0"
                onCountdownFinished?.invoke()
                dismissAllowingStateLoss()
            }
        }.start()
    }

    override fun onDestroyView() {
        countDownTimer?.cancel()
        countDownTimer = null
        super.onDestroyView()
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.apply {
            setLayout(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setGravity(Gravity.CENTER)
            setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
            setDimAmount(0.6f)
        }
    }
}
