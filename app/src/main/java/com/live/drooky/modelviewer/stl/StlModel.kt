package com.live.drooky.modelviewer.stl

import com.live.drooky.modelviewer.ArrayModel
import com.dmitrybrant.modelviewer.util.Util
import com.dmitrybrant.modelviewer.util.Util.calculateNormal
import java.io.*
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale
import java.util.regex.Pattern

class StlModel(inputStream: InputStream) : ArrayModel() {
    var facetCount = 0 // Store the facet count
    var filledVolume = 0.0 // Filled volume of the model
    var infillPercentage = 0.0 // Infill percentage of the model

    init {
        val stream = BufferedInputStream(inputStream, INPUT_BUFFER_SIZE)
        stream.mark(ASCII_TEST_SIZE)
        val isText = isTextFormat(stream)
        stream.reset()
        if (isText) {
            readText(stream)
        } else {
            readBinary(stream)
        }

        if (vertexCount <= 0 || vertexBuffer == null || normalBuffer == null) {
            throw IOException("Invalid model.")
        }

        calculateFilledVolume()
        calculateInfillPercentage()
    }

    public override fun initModelMatrix(boundSize: Float) {
        val zRotation = 180f
        val xRotation = -90.0f
        initModelMatrix(boundSize, xRotation, 0.0f, zRotation)
        var scale = getBoundScale(boundSize)
        if (scale == 0.0f) {
            scale = 1.0f
        }
        floorOffset = (minZ - centerMassZ) / scale
    }

    private fun isTextFormat(stream: InputStream): Boolean {
        val testBytes = ByteArray(ASCII_TEST_SIZE)
        val bytesRead = stream.read(testBytes, 0, testBytes.size)
        val string = String(testBytes, 0, bytesRead)
        return string.contains("solid") && string.contains("facet") && string.contains("vertex")
    }

    private fun readText(stream: InputStream) {
        val normals = mutableListOf<Float>()
        val vertices = mutableListOf<Float>()
        val reader = BufferedReader(InputStreamReader(stream), INPUT_BUFFER_SIZE)
        var line: String
        var lineArr: Array<String>
        val pattern = Pattern.compile("\\s+")
        var centerMassX = 0.0
        var centerMassY = 0.0
        var centerMassZ = 0.0
        val facetNormalRegex = "facet normal ".toRegex()
        val vertexRegex = "vertex ".toRegex()

        while (reader.readLine().also { line = it.orEmpty() } != null) {
            line = line.trim()
            if (line.startsWith("facet")) {
                facetCount++
                line = line.replaceFirst(facetNormalRegex, "").trim()
                lineArr = pattern.split(line, 0)
                val x = lineArr[0].toFloat()
                val y = lineArr[1].toFloat()
                val z = lineArr[2].toFloat()
                normals.add(x)
                normals.add(y)
                normals.add(z)
                normals.add(x)
                normals.add(y)
                normals.add(z)
                normals.add(x)
                normals.add(y)
                normals.add(z)
            } else if (line.startsWith("vertex")) {
                line = line.replaceFirst(vertexRegex, "").trim()
                lineArr = pattern.split(line, 0)
                val x = lineArr[0].toFloat()
                val y = lineArr[1].toFloat()
                val z = lineArr[2].toFloat()
                adjustMaxMin(x, y, z)
                vertices.add(x)
                vertices.add(y)
                vertices.add(z)
                centerMassX += x.toDouble()
                centerMassY += y.toDouble()
                centerMassZ += z.toDouble()
            }
        }

        vertexCount = vertices.size / 3
        this.centerMassX = (centerMassX / vertexCount).toFloat()
        this.centerMassY = (centerMassY / vertexCount).toFloat()
        this.centerMassZ = (centerMassZ / vertexCount).toFloat()

        var vbb = ByteBuffer.allocateDirect(vertices.size * BYTES_PER_FLOAT)
        vbb.order(ByteOrder.nativeOrder())
        vertexBuffer = vbb.asFloatBuffer()
        for (i in vertices.indices) {
            vertexBuffer!!.put(vertices[i])
        }
        vertexBuffer!!.position(0)

        vbb = ByteBuffer.allocateDirect(normals.size * BYTES_PER_FLOAT)
        vbb.order(ByteOrder.nativeOrder())
        normalBuffer = vbb.asFloatBuffer()
        for (i in normals.indices) {
            normalBuffer!!.put(normals[i])
        }
        normalBuffer!!.position(0)
    }

    private fun readBinary(inputStream: BufferedInputStream) {
        val chunkSize = 50
        val tempBytes = ByteArray(chunkSize)
        inputStream.skip(HEADER_SIZE.toLong())
        inputStream.read(tempBytes, 0, BYTES_PER_FLOAT)

        val vectorSize: Int = Util.readIntLe(tempBytes, 0)
        facetCount = vectorSize
        vertexCount = vectorSize * 3
        if (vertexCount < 0 || vertexCount > 10000000) {
            throw IOException("Invalid model.")
        }

        val vertexArray = FloatArray(vertexCount * COORDS_PER_VERTEX)
        val normalArray = FloatArray(vertexCount * COORDS_PER_VERTEX)
        var centerMassX = 0.0
        var centerMassY = 0.0
        var centerMassZ = 0.0
        var vertexPtr = 0
        var normalPtr = 0
        var haveNormals = false

        for (i in 0 until vectorSize) {
            inputStream.read(tempBytes, 0, tempBytes.size)
            val x = java.lang.Float.intBitsToFloat(Util.readIntLe(tempBytes, 0))
            val y = java.lang.Float.intBitsToFloat(Util.readIntLe(tempBytes, 4))
            val z = java.lang.Float.intBitsToFloat(Util.readIntLe(tempBytes, 8))
            normalArray[normalPtr++] = x
            normalArray[normalPtr++] = y
            normalArray[normalPtr++] = z
            normalArray[normalPtr++] = x
            normalArray[normalPtr++] = y
            normalArray[normalPtr++] = z
            normalArray[normalPtr++] = x
            normalArray[normalPtr++] = y
            normalArray[normalPtr++] = z
            if (!haveNormals) {
                if (x != 0.0f || y != 0.0f || z != 0.0f) {
                    haveNormals = true
                }
            }
            for (j in 0..2) {
                val vx = java.lang.Float.intBitsToFloat(Util.readIntLe(tempBytes, 12 + j * 12))
                val vy = java.lang.Float.intBitsToFloat(Util.readIntLe(tempBytes, 16 + j * 12))
                val vz = java.lang.Float.intBitsToFloat(Util.readIntLe(tempBytes, 20 + j * 12))
                adjustMaxMin(vx, vy, vz)
                centerMassX += vx.toDouble()
                centerMassY += vy.toDouble()
                centerMassZ += vz.toDouble()
                vertexArray[vertexPtr++] = vx
                vertexArray[vertexPtr++] = vy
                vertexArray[vertexPtr++] = vz
            }
        }

        this.centerMassX = (centerMassX / vertexCount).toFloat()
        this.centerMassY = (centerMassY / vertexCount).toFloat()
        this.centerMassZ = (centerMassZ / vertexCount).toFloat()

        if (!haveNormals) {
            val customNormal = FloatArray(3)
            var i = 0
            while (i < vertexCount) {
                calculateNormal(
                    vertexArray[i * 3], vertexArray[i * 3 + 1], vertexArray[i * 3 + 2],
                    vertexArray[(i + 1) * 3], vertexArray[(i + 1) * 3 + 1], vertexArray[(i + 1) * 3 + 2],
                    vertexArray[(i + 2) * 3], vertexArray[(i + 2) * 3 + 1], vertexArray[(i + 2) * 3 + 2],
                    customNormal
                )
                for (j in 0..2) {
                    normalArray[(i + j) * 3] = customNormal[0]
                    normalArray[(i + j) * 3 + 1] = customNormal[1]
                    normalArray[(i + j) * 3 + 2] = customNormal[2]
                }
                i += 3
            }
        }
        var vbb = ByteBuffer.allocateDirect(vertexArray.size * BYTES_PER_FLOAT)
        vbb.order(ByteOrder.nativeOrder())
        vertexBuffer = vbb.asFloatBuffer()
        vertexBuffer!!.put(vertexArray)
        vertexBuffer!!.position(0)

        vbb = ByteBuffer.allocateDirect(normalArray.size * BYTES_PER_FLOAT)
        vbb.order(ByteOrder.nativeOrder())
        normalBuffer = vbb.asFloatBuffer()
        normalBuffer!!.put(normalArray)
        normalBuffer!!.position(0)
    }

    private fun calculateFilledVolume() {
        if (vertexBuffer != null) {
            val vertices = FloatArray(vertexCount * COORDS_PER_VERTEX)
            vertexBuffer!!.get(vertices)
            vertexBuffer!!.rewind()

            var totalVolume = 0.0

            for (i in 0 until vertexCount step 3) {
                val x1 = vertices[i * 3].toDouble()
                val y1 = vertices[i * 3 + 1].toDouble()
                val z1 = vertices[i * 3 + 2].toDouble()

                val x2 = vertices[(i + 1) * 3].toDouble()
                val y2 = vertices[(i + 1) * 3 + 1].toDouble()
                val z2 = vertices[(i + 1) * 3 + 2].toDouble()

                val x3 = vertices[(i + 2) * 3].toDouble()
                val y3 = vertices[(i + 2) * 3 + 1].toDouble()
                val z3 = vertices[(i + 2) * 3 + 2].toDouble()

                // Signed volume of the tetrahedron formed by the triangle and origin
                val signedVolume = (x1 * (y2 * z3 - y3 * z2) -
                        x2 * (y1 * z3 - y3 * z1) +
                        x3 * (y1 * z2 - y2 * z1)) / 6.0

                totalVolume += signedVolume
            }

            // Take absolute value since volume should be positive
            filledVolume = Math.abs(totalVolume) / 1000.0
        }
    }
   /* private fun calculateFilledVolume() {
        if (vertexBuffer != null) {
            val vertices = FloatArray(vertexCount * COORDS_PER_VERTEX)
            vertexBuffer!!.get(vertices)
            vertexBuffer!!.rewind()

            var totalVolume = 0.0
            for (i in 0 until vertexCount step 3) {
                val x1 = vertices[i * 3]
                val y1 = vertices[i * 3 + 1]
                val z1 = vertices[i * 3 + 2]
                val x2 = vertices[(i + 1) * 3]
                val y2 = vertices[(i + 1) * 3 + 1]
                val z2 = vertices[(i + 1) * 3 + 2]
                val x3 = vertices[(i + 2) * 3]
                val y3 = vertices[(i + 2) * 3 + 1]
                val z3 = vertices[(i + 2) * 3 + 2]

                val volume = Math.abs(
                    (x1 * (y2 * z3 - y3 * z2) -
                            y1 * (x2 * z3 - x3 * z2) +
                            z1 * (x2 * y3 - x3 * y2)) / 6.0
                )
                totalVolume += volume
            }
            filledVolume = totalVolume
        }
    }*/

    private fun calculateInfillPercentage() {
        val boundingBoxVolume = (maxX - minX) * (maxY - minY) * (maxZ - minZ)
        infillPercentage = if (boundingBoxVolume > 0) {
            (filledVolume / boundingBoxVolume) * 100
        } else {
            0.0
        }
    }

    fun getVolume(): String = filledVolume.toString()


    fun getDimensions(): Triple<String, String, String>? {
        return if (vertexBuffer != null && normalBuffer != null) {
            val width = String.format(Locale.US,"%.2f", maxX - minX)
            val height = String.format(Locale.US,"%.2f", maxY - minY)
            val depth = String.format(Locale.US,"%.2f", maxZ - minZ)
            Triple(width, height, depth)
        } else {
            null
        }
    }

    fun getInfillPercentage(): String = String.format(Locale.US,"%.2f%%", infillPercentage)

    companion object {
        private const val HEADER_SIZE = 80
        private const val ASCII_TEST_SIZE = 256
    }
}
