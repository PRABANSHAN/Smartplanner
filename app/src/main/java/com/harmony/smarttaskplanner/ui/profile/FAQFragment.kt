package com.harmony.smarttaskplanner.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.harmony.smarttaskplanner.databinding.FragmentFaqBinding

class FAQFragment : Fragment() {

    private var _binding: FragmentFaqBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFaqBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        val faqList = listOf(
            FaqItem(
                "What is Schedora?",
                "Schedora is a smart task and monthly planner app that helps you manage daily tasks, events, and expenses efficiently."
            ),
            FaqItem(
                "How do I add a task?",
                "Go to the Today screen and tap the + button. Enter the details and save."
            ),
            FaqItem(
                "How do reminders work?",
                "If reminder is enabled while creating a task or event, you will receive a notification before the deadline."
            ),
            FaqItem(
                "Can I track event expenses?",
                "Yes. On the event date, open the event and enter expenses under different categories."
            ),
            FaqItem(
                "Is my data secure?",
                "Yes. Your data is stored locally on your device. If App Lock is enabled, your app is protected using biometric or device security."
            )
        )

        binding.recyclerFaq.adapter = FAQAdapter(faqList)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
