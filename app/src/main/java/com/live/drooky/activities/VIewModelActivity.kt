package com.live.drooky.activities

import android.content.ContentResolver
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContentResolverCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.get
import androidx.core.view.updatePadding
import com.dmitrybrant.modelviewer.util.Util.closeSilently
import com.google.gson.Gson
import com.live.drooky.R
import com.live.drooky.controller.MyApplication
import com.live.drooky.databinding.ActivityViewModelBinding
import com.live.drooky.model.LibraryDetailResponse
import com.live.drooky.modelviewer.Model
import com.live.drooky.modelviewer.ModelSurfaceView
import com.live.drooky.modelviewer.obj.ObjModel
import com.live.drooky.modelviewer.ply.PlyModel
import com.live.drooky.modelviewer.stl.StlModel
import com.live.drooky.utils.gone
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.core.Observable
import io.reactivex.rxjava3.disposables.CompositeDisposable
import io.reactivex.rxjava3.schedulers.Schedulers
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayInputStream
import java.io.File
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

class VIewModelActivity : AppCompatActivity() {
    private lateinit var binding: ActivityViewModelBinding
    private var modelView: ModelSurfaceView? = null

    //    private var model: BookingHistoryResponse.Body? = null
    private var image = ""
    private var from = ""
    private var dataList : ArrayList<LibraryDetailResponse.Body.Folder.File>? = null


    private val disposables = CompositeDisposable()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityViewModelBinding.inflate(layoutInflater)
        setContentView(binding.root)
        window.statusBarColor = getColor(R.color.app_color)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = false
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            view.updatePadding(
                left = systemBars.left,
                bottom = view.paddingBottom+10,
                right = systemBars.right,
                top = systemBars.top
            )
            insets
        }
        dataList = intent.getSerializableExtra("data") as? ArrayList<LibraryDetailResponse.Body.Folder.File>
//        model = intent.getSerializableExtra("model") as? BookingHistoryResponse.Body
        image = intent.getStringExtra("model") ?: ""
        from = intent.getStringExtra("from") ?: ""
        binding.iv1.setOnClickListener {
            finish()
        }

        if (from == "product") {
            setSpinnerFiles()
        } else {
            binding.clFiles.gone()
            getExistingImage()
        }

    }

    private fun getExistingImage() {
        val existingFile = getExistingModelFile(image.replace(" ",""))
        if (existingFile == null) {
            Log.d("fsdfsdgsdg", image)
            download3DModel(
                "https://3dupload-storage.s3.eu-central-1.amazonaws.com/$image", image.replace(" ","")
            ) { file ->

                if (file != null) {
                    beginLoadModel(file.toUri())
                } else {
                    Toast.makeText(
                        this, getString(R.string.failed_to_download_3d_model), Toast.LENGTH_SHORT
                    ).show()
                }
            }
        } else {
            Log.d("fsdfsdgsdg", "sfffffffffffffffffff")
            beginLoadModel(existingFile.toUri())
        }
    }

    private fun download3DModel(urlString: String, name: String, callback: (File?) -> Unit) {
        Thread {
            try {
                val url = URL(urlString)
                val connection = url.openConnection() as HttpURLConnection
                connection.connect()

                val responseCode = connection.responseCode
                Log.d("DownloadDebug", "Response Code: $responseCode")
                Log.d("DownloadDebug", "Response Code: $name")

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    connection.inputStream.use { input ->
                        val file = File(cacheDir, name)
                        file.parentFile?.mkdirs()
                        file.outputStream().use { output ->
                            input.copyTo(output)
                        }
                        Log.d("DownloadPath", "Saved at: ${file.absolutePath}")
                        runOnUiThread { callback(file) }
                    }
                } else {
                    Log.e("DownloadError", "Failed with code: $responseCode, message: ${connection.responseMessage}")
                    runOnUiThread { callback(null) }
                }

            } catch (e: Exception) {
                e.printStackTrace()
                Log.d("DownloadPathadass", e.message.toString())

                runOnUiThread { callback(null) }
            }
        }.start()
    }


    private fun beginLoadModel(uri: Uri) {
        binding.progressBar.visibility = View.VISIBLE

        disposables.add(
            Observable.fromCallable {
                var model: Model? = null
                var stream: InputStream? = null
                try {
                    val cr = applicationContext.contentResolver
                    val fileName = getFileName(cr, uri)
                    stream = if ("http" == uri.scheme || "https" == uri.scheme) {
                        val client = OkHttpClient()
                        val request: Request = Request.Builder().url(uri.toString()).build()
                        val response = client.newCall(request).execute()
                        ByteArrayInputStream(response.body!!.bytes())
                    } else {
                        cr.openInputStream(uri)
                    }
                    if (stream != null) {
                        if (!fileName.isNullOrEmpty()) {
                            model = when {
                                fileName.lowercase(Locale.ROOT).endsWith(".stl") -> {
                                    StlModel(stream)
                                }

                                fileName.lowercase(Locale.ROOT).endsWith(".obj") -> {
                                    ObjModel(stream)
                                }

                                fileName.lowercase(Locale.ROOT).endsWith(".ply") -> {
                                    PlyModel(stream)
                                }

                                else -> {
                                    // assume it's STL.
                                    StlModel(stream)
                                }
                            }
                            model.title = fileName
                        } else {
                            model = StlModel(stream)
                        }
                    }
                    MyApplication.currentModel = model
                    model!!
                } finally {
                    closeSilently(stream)
                }
            }.subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread())
                .doAfterTerminate {
                    binding.progressBar.visibility = View.GONE
                }.subscribe({
                    setCurrentModel(it)
                }, {
                    it.printStackTrace()
                })
        )
    }

    private fun createNewModelView(model: Model?) {
        if (modelView != null) {
            binding.containerView.removeView(modelView)
        }

        modelView = ModelSurfaceView(this, model)
        binding.containerView.addView(modelView, 0)
    }

    private fun getFileName(cr: ContentResolver, uri: Uri): String? {
        if ("content" == uri.scheme) {
            val projection = arrayOf(MediaStore.MediaColumns.DISPLAY_NAME)
            ContentResolverCompat.query(
                cr, uri, projection, null, null, null, null as CancellationSignal?
            )?.use { metaCursor ->
                if (metaCursor.moveToFirst()) {
                    return metaCursor.getString(0)
                }
            }
        }
        return uri.lastPathSegment
    }

    private fun setCurrentModel(model: Model) {
        createNewModelView(model)
        title = model.title
        binding.progressBar.visibility = View.GONE
    }

    private fun getExistingModelFile(name: String): File? {
        val modelFile = File(cacheDir, name)
        return if (modelFile.exists()) modelFile else null
    }

    private fun setSpinnerFiles() {
        val list = dataList?.map { it.original_name ?: "" } ?: emptyList()
        Log.d("safsdfvdsbsdbsdfdsf", Gson().toJson(list))
        val arrayAdapter: ArrayAdapter<String> = ArrayAdapter(this, R.layout.select_spinner, list)
        arrayAdapter.setDropDownViewResource(R.layout.select_spinner)
        binding.spinnerFiles.adapter = arrayAdapter
        binding.spinnerFiles.dropDownVerticalOffset = 140

        binding.spinnerFiles.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?, view: View?, position: Int, id: Long
            ) {
                try {
                    val textView: View = (parent?.getChildAt(0) as View)
                    val tvSpinner = textView.findViewById<TextView>(R.id.tvSpinner)

                    tvSpinner.setTextColor(
                        ContextCompat.getColorStateList(
                            this@VIewModelActivity, R.color.text_color_grey
                        )
                    )
                    image = dataList?.get(position)?.storage_key ?: ""
                    Log.d("ssafdsddsgsgdg", image)
                    getExistingImage()


                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

}