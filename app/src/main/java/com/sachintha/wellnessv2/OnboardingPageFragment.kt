package com.sachintha.wellnessv2

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment

class OnboardingPageFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.onboarding_page_layout, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Find the views in the layout
        val titleTextView = view.findViewById<TextView>(R.id.text_title)
        val descriptionTextView = view.findViewById<TextView>(R.id.text_description)
        val imageView = view.findViewById<ImageView>(R.id.image_onboarding)

        // Set the content based on the arguments passed to this fragment
        arguments?.let {
            titleTextView.text = it.getString(ARG_TITLE)
            descriptionTextView.text = it.getString(ARG_DESCRIPTION)
            imageView.setImageResource(it.getInt(ARG_IMAGE_RES))
        }
    }

    companion object {
        private const val ARG_TITLE = "title"
        private const val ARG_DESCRIPTION = "description"
        private const val ARG_IMAGE_RES = "image_res"

        // A helper function to create a new instance of this fragment with arguments
        fun newInstance(title: String, description: String, imageRes: Int): OnboardingPageFragment {
            val fragment = OnboardingPageFragment()
            val args = Bundle().apply {
                putString(ARG_TITLE, title)
                putString(ARG_DESCRIPTION, description)
                putInt(ARG_IMAGE_RES, imageRes)
            }
            fragment.arguments = args
            return fragment
        }
    }
}