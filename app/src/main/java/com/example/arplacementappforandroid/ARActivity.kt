package com.example.arplacementappforandroid

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.ar.core.ArCoreApk
import com.google.ar.core.HitResult
import com.google.ar.sceneform.AnchorNode
import com.google.ar.sceneform.math.Vector3
import com.google.ar.sceneform.rendering.Color
import com.google.ar.sceneform.rendering.MaterialFactory
import com.google.ar.sceneform.rendering.ShapeFactory
import com.google.ar.sceneform.ux.ArFragment
import com.google.ar.sceneform.ux.TransformableNode

class ARActivity : AppCompatActivity() {
        private lateinit var arFragment: ArFragment
        private var placedObject: AnchorNode? = null
        private var drillName: String = "Drill"

        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)

            // Check for AR support
            val availability = ArCoreApk.getInstance().checkAvailability(this)
            if (availability.isUnsupported) {
                Toast.makeText(this, "AR is not supported on this device", Toast.LENGTH_LONG).show()
                finish()
                return
            }

            setContentView(R.layout.ar)

            // Receive drill name from intent
            drillName = intent.getStringExtra("DRILL_NAME") ?: "Drill"

            // Find AR fragment
            arFragment = supportFragmentManager.findFragmentById(R.id.arFragment) as ArFragment

            // Set listener for plane taps
            arFragment.setOnTapArPlaneListener { hitResult: HitResult, _, _ ->
                // If an object is already placed, remove it
                placedObject?.let {
                    arFragment.arSceneView.scene.removeChild(it)
                    it.anchor?.detach()
                    placedObject = null
                }

                // Determine the object to place based on the selected drill
                val materialFuture = when (drillName) {
                    "Drill 1 (Red Cube)" -> MaterialFactory.makeOpaqueWithColor(this, Color(1.0f, 0.0f, 0.0f))
                    "Drill 2 (Blue Cone)" -> MaterialFactory.makeOpaqueWithColor(this, Color(0.0f, 0.0f, 1.0f))
                    "Drill 3 (Green Sphere)" -> MaterialFactory.makeOpaqueWithColor(this, Color(0.0f, 1.0f, 0.0f))
                    else -> MaterialFactory.makeOpaqueWithColor(this, Color(1.0f, 1.0f, 1.0f)) // Default to white
                }

                // Create the object and place it
                materialFuture.thenAccept { material ->
                    val shape = when (drillName) {
                        "Drill 1 (Red Cube)" -> ShapeFactory.makeCube(Vector3(0.1f, 0.1f, 0.1f), Vector3(0f, 0.05f, 0f), material)
                        "Drill 2 (Blue Cone)" -> ShapeFactory.makeCylinder(0.1f, 0.2f, Vector3(0f, 0.1f, 0f), material)
                        "Drill 3 (Green Sphere)" -> ShapeFactory.makeSphere(0.1f, Vector3(0f, 0.1f, 0f), material)
                        else -> ShapeFactory.makeCube(Vector3(0.1f, 0.1f, 0.1f), Vector3(0f, 0.05f, 0f), material)
                    }

                    val anchor = hitResult.createAnchor()
                    val anchorNode = AnchorNode(anchor)
                    anchorNode.parent = arFragment.arSceneView.scene

                    val node = TransformableNode(arFragment.transformationSystem)
                    node.renderable = shape
                    node.parent = anchorNode
                    node.select()

                    // Store a reference to the newly placed object
                    placedObject = anchorNode
                }
            }
        }
    }

