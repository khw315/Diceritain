package khw315.diceritain.ui.maps

/**
 * Bottom sheet dialog allowing the user to switch between Google Map display
 * types. The currently active map type is preselected and the chosen value is
 * communicated back via [MapTypeListener].
 */

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.gms.maps.GoogleMap
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import khw315.diceritain.R
import khw315.diceritain.databinding.BottomSheetMapTypeBinding

class MapTypeBottomSheet(
    private val currentMapType: Int,
    private val listener: MapTypeListener,
) : BottomSheetDialogFragment() {

    private var _binding: BottomSheetMapTypeBinding? = null
    private val binding get() = _binding!!

    interface MapTypeListener {
        fun onMapTypeSelected(mapType: Int)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = BottomSheetMapTypeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Check the radio button that represents the current map type so the
        // user can see which option is active when the sheet appears.
        when (currentMapType) {
            GoogleMap.MAP_TYPE_HYBRID -> binding.radioSatellite.isChecked = true
            GoogleMap.MAP_TYPE_TERRAIN -> binding.radioTerrain.isChecked = true
            else -> binding.radioDefault.isChecked = true
        }

        // Notify the listener and dismiss the sheet whenever the selection
        // changes. Only one option can be selected at a time.
        binding.groupMapType.setOnCheckedChangeListener { _, checkedId ->
            val type = when (checkedId) {
                R.id.radio_satellite -> GoogleMap.MAP_TYPE_HYBRID
                R.id.radio_terrain -> GoogleMap.MAP_TYPE_TERRAIN
                else -> GoogleMap.MAP_TYPE_NORMAL
            }
            listener.onMapTypeSelected(type)
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
