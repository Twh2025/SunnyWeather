package com.sunnyweather.android.ui.place


import android.os.Bundle
import android.os.Handler  // 新增导入
import android.os.Looper   // 新增导入
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.sunnyweather.android.databinding.FragmentPlaceBinding  // 修正 Binding 导入（启用后自动生成）
import com.sunnyweather.android.logic.model.Place


class PlaceFragment : Fragment() {
    val viewModel by lazy { ViewModelProvider(this).get(PlaceViewModel::class.java) }
    private lateinit var adapter: PlaceAdapter
    private lateinit var binding: FragmentPlaceBinding  // 此时可解析

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentPlaceBinding.inflate(inflater, container, false)  // 绑定布局
        return binding.root  // 返回布局根视图
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {  // 替代已弃用的 onActivityCreated
        super.onViewCreated(view, savedInstanceState)
        // 初始化 RecyclerView
        binding.recyclerView.layoutManager = LinearLayoutManager(context)
        adapter = PlaceAdapter(this, viewModel.placeList)  // 确保 PlaceAdapter 构造参数匹配
        binding.recyclerView.adapter = adapter

        // 防抖搜索逻辑（修复 Handler/Looper 导入后可用）
        val handler = Handler(Looper.getMainLooper())
        binding.searchPlaceEdit.addTextChangedListener { editable ->
            val content = editable.toString().trim()
            handler.removeCallbacksAndMessages(null)
            if (content.isNotEmpty()) {
                handler.postDelayed({ viewModel.searchPlaces(content) }, 300)  // 300ms 防抖
            }
        }

        // 观察数据变化（修复 Result 类后可用）
        viewModel.placeLiveData.observe(viewLifecycleOwner, Observer { result ->
            val places = result.getOrNull()
            if (places != null) {
                binding.recyclerView.visibility = View.VISIBLE
                binding.bgImageView.visibility = View.GONE
                viewModel.placeList.clear()
                viewModel.placeList.addAll(places as Collection<out Place>)
                adapter.notifyDataSetChanged()
            } else {
                Toast.makeText(activity, "未能查询到任何地点", Toast.LENGTH_SHORT).show()
                result.exceptionOrNull()?.printStackTrace()
            }
        })
    }
}


