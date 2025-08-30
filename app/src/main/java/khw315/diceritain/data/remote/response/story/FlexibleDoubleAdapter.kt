package khw315.diceritain.data.remote.response.story

import com.google.gson.TypeAdapter
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonToken
import com.google.gson.stream.JsonWriter

/**
 * Gson adapter that interprets numbers whether they arrive as numeric strings or
 * actual numbers. Any unrecognized type is skipped and results in `null`.
 */
class FlexibleDoubleAdapter : TypeAdapter<Double?>() {
    override fun write(out: JsonWriter, value: Double?) {
        if (value == null) out.nullValue() else out.value(value)
    }

    override fun read(reader: JsonReader): Double? {
        return when (reader.peek()) {
            JsonToken.NULL -> { reader.nextNull(); null }
            JsonToken.NUMBER -> reader.nextDouble()
            JsonToken.STRING -> reader.nextString().toDoubleOrNull()
            else -> { reader.skipValue(); null }
        }
    }
}
