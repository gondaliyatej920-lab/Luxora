package com.luxora.glass

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.Segmentation
import com.google.mlkit.vision.segmentation.Segmenter
import com.google.mlkit.vision.segmentation.selfie.SelfieSegmenterOptions
import android.graphics.Bitmap.createScaledBitmap
import java.nio.ByteBuffer

class MainActivity : Activity() {
    private lateinit var preview: FrameLayout
    private lateinit var clock: TextView
    private lateinit var glass: TextView
    private lateinit var baseImage: ImageView
    private lateinit var foregroundImage: ImageView
    private lateinit var segmenter: Segmenter
    private var clockSize = 66f
    private var clockColor = Color.WHITE
    private var glassAlpha = 105
    private val colors = intArrayOf(Color.WHITE, Color.rgb(160,210,255), Color.rgb(255,210,160), Color.rgb(220,180,255), Color.rgb(170,255,210))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val options = SelfieSegmenterOptions.Builder()
            .setDetectorMode(SelfieSegmenterOptions.SINGLE_IMAGE_MODE)
            .build()
        segmenter = Segmentation.getClient(options)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 26, 22, 20)
            setBackgroundColor(Color.rgb(16,24,39))
        }
        val title = TextView(this).apply {
            text = "L U X O R A\nGlass Wallpaper Studio"
            setTextColor(Color.WHITE); textSize = 23f; gravity = Gravity.CENTER
        }
        root.addView(title, LinearLayout.LayoutParams(-1, 76))

        preview = FrameLayout(this).apply {
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(40,70,110), Color.rgb(15,25,45))).apply { cornerRadius = 32f }
            clipToOutline = true
        }
        baseImage = ImageView(this).apply { scaleType = ImageView.ScaleType.CENTER_CROP }
        foregroundImage = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = "Detected foreground for depth effect"
        }
        clock = TextView(this).apply {
            text = "9:41"; textSize = clockSize; setTextColor(clockColor)
            gravity = Gravity.CENTER; typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            setShadowLayer(18f, 0f, 5f, 0x88000000.toInt())
        }
        glass = TextView(this).apply {
            text = "YOUR PHOTO  •  YOUR STYLE"
            textSize = 12f; setTextColor(Color.WHITE); gravity = Gravity.CENTER
            setPadding(18, 12, 18, 12)
            background = glassDrawable(glassAlpha)
        }
        preview.addView(baseImage, FrameLayout.LayoutParams(-1,-1))
        preview.addView(clock, FrameLayout.LayoutParams(-1,-1))
        preview.addView(glass, FrameLayout.LayoutParams(-2,-2,Gravity.TOP or Gravity.CENTER_HORIZONTAL).apply { topMargin=28 })
        preview.addView(foregroundImage, FrameLayout.LayoutParams(-1,-1))
        root.addView(preview, LinearLayout.LayoutParams(-1, 330).apply { bottomMargin=16 })

        root.addView(button("Choose photo & create automatic depth") { openPhotoPicker() }, matchWrap())
        root.addView(label("Clock size"))
        root.addView(SeekBar(this).apply {
            max=100; progress=46
            setOnSeekBarChangeListener(slider { clockSize=34f+it*0.75f; clock.textSize=clockSize })
        }, matchWrap())
        root.addView(label("Glass transparency"))
        root.addView(SeekBar(this).apply {
            max=230; progress=glassAlpha
            setOnSeekBarChangeListener(slider { glassAlpha=it; glass.background=glassDrawable(it) })
        }, matchWrap())
        root.addView(label("Font style"))
        root.addView(Spinner(this).apply {
            adapter=ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, arrayOf("Modern","Serif","Thin","Bold"))
            onItemSelectedListener=object: AdapterView.OnItemSelectedListener {
                override fun onNothingSelected(p:android.widget.AdapterView<*>?) {}
                override fun onItemSelected(p:android.widget.AdapterView<*>?,v:View?,pos:Int,id:Long) {
                    clock.typeface=when(pos) {
                        1 -> Typeface.SERIF
                        2 -> Typeface.create("sans-serif-thin",Typeface.NORMAL)
                        3 -> Typeface.create("sans-serif",Typeface.BOLD)
                        else -> Typeface.create("sans-serif-light",Typeface.NORMAL)
                    }
                }
            }
        }, matchWrap())
        root.addView(label("Clock colour"))
        val row=LinearLayout(this).apply { gravity=Gravity.CENTER }
        colors.forEach { c ->
            val dot=View(this).apply {
                background=GradientDrawable().apply { shape=GradientDrawable.OVAL; setColor(c); setStroke(2,Color.WHITE) }
                setOnClickListener { clockColor=c; clock.setTextColor(c) }
            }
            row.addView(dot,LinearLayout.LayoutParams(42,42).apply { setMargins(8,6,8,6) })
        }
        root.addView(row,matchWrap())
        root.addView(button("Save wallpaper preview") {
            Toast.makeText(this,"Depth preview ready. Screenshot to save it.",Toast.LENGTH_LONG).show()
        },LinearLayout.LayoutParams(-1,54).apply { topMargin=14 })
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun glassDrawable(alpha:Int)=GradientDrawable().apply {
        setColor(Color.argb(alpha,255,255,255)); cornerRadius=36f
        setStroke(1,Color.argb(110,255,255,255))
    }
    private fun label(s:String)=TextView(this).apply { text=s; setTextColor(Color.rgb(205,220,240)); textSize=14f; setPadding(4,12,4,2) }
    private fun button(s:String,action:()->Unit)=Button(this).apply { text=s; setOnClickListener { action() } }
    private fun matchWrap()=LinearLayout.LayoutParams(-1,-2)
    private fun slider(change:(Int)->Unit)=object:SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(seekBar:SeekBar?,progress:Int,fromUser:Boolean)=change(progress)
        override fun onStartTrackingTouch(seekBar:SeekBar?) {}
        override fun onStopTrackingTouch(seekBar:SeekBar?) {}
    }
    private fun openPhotoPicker() {
        val intent=Intent(Intent.ACTION_OPEN_DOCUMENT).apply { addCategory(Intent.CATEGORY_OPENABLE); type="image/*" }
        startActivityForResult(intent,44)
    }
    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?) {
        super.onActivityResult(requestCode,resultCode,data)
        if(requestCode==44 && resultCode==Activity.RESULT_OK) {
            val uri=data?.data ?: return
            try {
                val bitmap=contentResolver.openInputStream(uri).use { BitmapFactory.decodeStream(it) } ?: return
                baseImage.setImageBitmap(bitmap)
                foregroundImage.setImageDrawable(null)
                Toast.makeText(this,"Finding the person in your photo…",Toast.LENGTH_SHORT).show()
                val input=InputImage.fromBitmap(bitmap,0)
                segmenter.process(input)
                    .addOnSuccessListener { mask ->
                        val maskBitmap=Bitmap.createBitmap(mask.width,mask.height,Bitmap.Config.ARGB_8888)
                        val buffer:ByteBuffer=mask.buffer
                        buffer.rewind()
                        val pixels=IntArray(mask.width*mask.height)
                        for(i in pixels.indices) {
                            val confidence=buffer.float.coerceIn(0f,1f)
                            val alpha=(confidence*255).toInt()
                            pixels[i]=Color.argb(alpha,255,255,255)
                        }
                        maskBitmap.setPixels(pixels,0,mask.width,0,0,mask.width,mask.height)
                        val scaledMask=createScaledBitmap(maskBitmap,bitmap.width,bitmap.height,true)
                        val foreground=bitmap.copy(Bitmap.Config.ARGB_8888,true)
                        val source=IntArray(bitmap.width*bitmap.height)
                        val alphaPixels=IntArray(source.size)
                        foreground.getPixels(source,0,bitmap.width,0,0,bitmap.width,bitmap.height)
                        scaledMask.getPixels(alphaPixels,0,bitmap.width,0,0,bitmap.width,bitmap.height)
                        for(i in source.indices) {
                            val a=Color.alpha(alphaPixels[i])
                            source[i]=(source[i] and 0x00FFFFFF) or (a shl 24)
                        }
                        foreground.setPixels(source,0,bitmap.width,0,0,bitmap.width,bitmap.height)
                        foregroundImage.setImageBitmap(foreground)
                        Toast.makeText(this,"Automatic depth effect applied!",Toast.LENGTH_LONG).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this,"Could not detect a person. Try a clear photo with one person.",Toast.LENGTH_LONG).show()
                    }
            } catch (_:Exception) {
                Toast.makeText(this,"Could not open that photo",Toast.LENGTH_SHORT).show()
            }
        }
    }
    override fun onDestroy() {
        super.onDestroy()
        segmenter.close()
    }
}
