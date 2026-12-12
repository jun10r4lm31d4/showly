package com.michaldrabik.ui_base.utilities.extensions

import android.os.Bundle
import android.os.Parcelable
import androidx.core.os.BundleCompat
import androidx.fragment.app.Fragment
import java.io.Serializable

@Suppress("UNCHECKED_CAST")
fun bundleOf(vararg pairs: Pair<String, Any?>): Bundle =
  Bundle(pairs.size).apply {
    for ((key, value) in pairs) {
      when (value) {
        null -> putString(key, null)
        is Boolean -> putBoolean(key, value)
        is Byte -> putByte(key, value)
        is Char -> putChar(key, value)
        is Double -> putDouble(key, value)
        is Float -> putFloat(key, value)
        is Int -> putInt(key, value)
        is Long -> putLong(key, value)
        is Short -> putShort(key, value)
        is Bundle -> putBundle(key, value)
        is CharSequence -> putCharSequence(key, value)
        is Parcelable -> putParcelable(key, value)
        is BooleanArray -> putBooleanArray(key, value)
        is ByteArray -> putByteArray(key, value)
        is CharArray -> putCharArray(key, value)
        is DoubleArray -> putDoubleArray(key, value)
        is FloatArray -> putFloatArray(key, value)
        is IntArray -> putIntArray(key, value)
        is LongArray -> putLongArray(key, value)
        is ShortArray -> putShortArray(key, value)
        is Array<*> -> when {
          value.isArrayOf<String>() -> putStringArray(key, value as Array<String>)
          value.isArrayOf<CharSequence>() -> putCharSequenceArray(key, value as Array<CharSequence>)
          value.isArrayOf<Parcelable>() -> putParcelableArray(key, value as Array<Parcelable>)
          else -> throw IllegalArgumentException("Unsupported array type: ${value::class.java}")
        }
        is Serializable -> putSerializable(key, value)
        else -> throw IllegalArgumentException("Unsupported type: ${value::class.java}")
      }
    }
  }

fun Fragment.requireString(
  key: String?,
  default: String? = null,
) = requireArguments().getString(key, default)!!

fun Fragment.requireStringArray(key: String?) = requireArguments().getStringArrayList(key)!!

fun Fragment.requireLong(key: String?) = requireArguments().getLong(key)

fun Fragment.requireLongArray(key: String?) = requireArguments().getLongArray(key)!!

fun Fragment.requireBoolean(key: String?) = requireArguments().getBoolean(key)

@Suppress("UNCHECKED_CAST")
inline fun <reified T> Fragment.requireSerializable(key: String?): T =
  BundleCompat.getSerializable(requireArguments(), key, Serializable::class.java) as T

inline fun <reified T : Parcelable> Fragment.requireParcelable(key: String?): T =
  BundleCompat.getParcelable(requireArguments(), key, T::class.java)!!

inline fun <reified T : Parcelable> Fragment.optionalParcelable(key: String?): T? =
  BundleCompat.getParcelable(requireArguments(), key, T::class.java)

inline fun <reified T : Parcelable> Bundle.requireParcelable(key: String): T =
  BundleCompat.getParcelable(this, key, T::class.java)!!

inline fun <reified T : Parcelable> Bundle.optionalParcelable(key: String): T? =
  BundleCompat.getParcelable(this, key, T::class.java)

inline fun <reified T : Serializable> Bundle.requireSerializable(key: String): T =
  BundleCompat.getSerializable(this, key, T::class.java)!!
