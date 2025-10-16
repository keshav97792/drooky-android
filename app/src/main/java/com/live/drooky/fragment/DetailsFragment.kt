package com.live.drooky.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.live.drooky.databinding.FragmentDetailsLayoutBinding

class DetailsFragment : Fragment() {

    private var _binding: FragmentDetailsLayoutBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentDetailsLayoutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

      initListener()
    }

    private fun initListener() {
         binding.apply {

         }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
