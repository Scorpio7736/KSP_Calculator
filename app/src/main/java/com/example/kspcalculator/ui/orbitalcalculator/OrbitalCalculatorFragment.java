package com.example.kspcalculator.ui.orbitalcalculator;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.kspcalculator.R;
import com.example.kspcalculator.data.StockOrbit;
import com.example.kspcalculator.databinding.FragmentOrbitalCalculatorBinding;
import com.example.kspcalculator.math.KspTransferMath;
import com.example.kspcalculator.math.ParkingAltitudeUnit;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.ParsePosition;
import java.util.List;

public class OrbitalCalculatorFragment extends Fragment {
    private FragmentOrbitalCalculatorBinding binding;
    private StockOrbit origin = StockOrbit.KERBIN;
    private StockOrbit destination = StockOrbit.DUNA;
    private String parkingText = "100000";
    private ParkingAltitudeUnit parkingUnit = ParkingAltitudeUnit.METRES;
    private boolean showEjection;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        binding = FragmentOrbitalCalculatorBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (savedInstanceState != null) {
            origin = StockOrbit.valueOf(savedInstanceState.getString("origin", origin.name()));
            destination = StockOrbit.valueOf(savedInstanceState.getString("destination", destination.name()));
            parkingText = savedInstanceState.getString("parkingAltitude", parkingText);
            parkingUnit = ParkingAltitudeUnit.valueOf(savedInstanceState.getString("parkingUnit", parkingUnit.name()));
            showEjection = savedInstanceState.getBoolean("showEjection", showEjection);
        }

        List<StockOrbit> origins = StockOrbit.getOrigins();
        binding.transferOrigin.setAdapter(createAdapter(origins));
        binding.transferOrigin.setText(origin.toString(), false);
        binding.transferOrigin.setOnItemClickListener((parent, item, position, id) -> {
            origin = (StockOrbit) parent.getItemAtPosition(position);
            updateDestinations();
            calculate();
        });
        updateDestinations();
        binding.transferDestination.setOnItemClickListener((parent, item, position, id) -> {
            destination = (StockOrbit) parent.getItemAtPosition(position);
            calculate();
        });

        binding.parkingAltitude.setText(parkingText);
        binding.parkingAltitude.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable editable) {
                parkingText = editable.toString();
                calculate();
            }
        });

        binding.parkingUnitToggle.check(parkingUnit == ParkingAltitudeUnit.METRES
                ? R.id.parking_unit_m : R.id.parking_unit_km);
        binding.parkingUnitToggle.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                changeParkingUnit(checkedId == R.id.parking_unit_m
                        ? ParkingAltitudeUnit.METRES : ParkingAltitudeUnit.KILOMETRES);
            }
        });

        binding.diagramToggle.check(showEjection ? R.id.show_ejection_angle : R.id.show_phase_angle);
        binding.transferDiagram.setShowEjection(showEjection);
        binding.diagramToggle.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                showEjection = checkedId == R.id.show_ejection_angle;
                binding.transferDiagram.setShowEjection(showEjection);
            }
        });
        calculate();
    }

    private ArrayAdapter<StockOrbit> createAdapter(List<StockOrbit> bodies) {
        return new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, bodies);
    }

    private void updateDestinations() {
        List<StockOrbit> destinations = origin.getDestinations();
        if (!destinations.contains(destination)) {
            destination = destinations.get(0);
        }
        binding.transferDestination.setAdapter(createAdapter(destinations));
        binding.transferDestination.setText(destination.toString(), false);
    }

    @Nullable
    private BigDecimal parseParkingAltitude() {
        String input = parkingText.trim();
        ParsePosition position = new ParsePosition(0);
        DecimalFormat format = (DecimalFormat) NumberFormat.getNumberInstance();
        format.setGroupingUsed(false);
        format.setParseBigDecimal(true);
        Number parsed = format.parse(input, position);
        if (!(parsed instanceof BigDecimal) || position.getIndex() != input.length()) {
            return null;
        }
        return (BigDecimal) parsed;
    }

    private void changeParkingUnit(ParkingAltitudeUnit newUnit) {
        if (newUnit == parkingUnit) {
            return;
        }
        BigDecimal previousAltitude = parseParkingAltitude();
        ParkingAltitudeUnit previousUnit = parkingUnit;
        parkingUnit = newUnit;

        if (previousAltitude == null) {
            calculate();
            return;
        }
        BigDecimal converted = parkingUnit.fromMetres(previousUnit.toMetres(previousAltitude)).stripTrailingZeros();
        NumberFormat format = NumberFormat.getNumberInstance();
        format.setGroupingUsed(false);
        format.setMaximumFractionDigits(Math.max(0, converted.scale()));
        // Changing the text invokes the same immediate recalculation as typing an altitude.
        binding.parkingAltitude.setText(format.format(converted));
        binding.parkingAltitude.setSelection(binding.parkingAltitude.length());
    }

    private void calculate() {
        double phaseAngle = KspTransferMath.phaseAngleDegrees(origin.getOrbitRadius(), destination.getOrbitRadius());
        binding.resultPhase.setText(getString(R.string.transfer_angle_value, phaseAngle));

        BigDecimal parsed = parseParkingAltitude();
        double altitude = parsed != null ? parkingUnit.toMetres(parsed).doubleValue() : Double.NaN;
        if (!Double.isFinite(altitude) || altitude < 0) {
            clearEjectionResults(phaseAngle, getString(R.string.transfer_invalid_altitude));
            return;
        }
        if (altitude < origin.getAtmosphereHeight()) {
            NumberFormat format = NumberFormat.getNumberInstance();
            BigDecimal atmosphereHeight = parkingUnit.fromMetres(BigDecimal.valueOf(origin.getAtmosphereHeight()));
            String unit = getString(parkingUnit == ParkingAltitudeUnit.METRES
                    ? R.string.transfer_metre_unit : R.string.transfer_kilometre_unit);
            clearEjectionResults(phaseAngle, getString(R.string.transfer_atmosphere_error,
                    format.format(atmosphereHeight), unit));
            return;
        }
        if (altitude + origin.getBodyRadius() >= origin.getSoiRadius()) {
            clearEjectionResults(phaseAngle, getString(R.string.transfer_soi_error));
            return;
        }

        KspTransferMath.TransferResult result;
        try {
            result = origin.transferTo(destination, altitude);
        } catch (IllegalArgumentException exception) {
            clearEjectionResults(phaseAngle, getString(R.string.transfer_calculation_error));
            return;
        }

        binding.parkingAltitudeLayout.setError(null);
        binding.resultEjectionAngle.setText(getString(R.string.transfer_angle_value, result.ejectionAngleDegrees));
        binding.resultEjectionVelocity.setText(getString(R.string.transfer_speed_value, result.ejectionVelocityMps));
        binding.resultBurn.setText(getString(R.string.transfer_speed_value, result.ejectionBurnDeltaVMps));
        binding.transferDiagram.setTransfer(origin, destination, phaseAngle, altitude, result);
    }

    private void clearEjectionResults(double phaseAngle, String error) {
        binding.parkingAltitudeLayout.setError(error);
        binding.resultEjectionAngle.setText(R.string.transfer_unavailable);
        binding.resultEjectionVelocity.setText(R.string.transfer_unavailable);
        binding.resultBurn.setText(R.string.transfer_unavailable);
        binding.transferDiagram.setTransfer(origin, destination, phaseAngle, Double.NaN, null);
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("origin", origin.name());
        outState.putString("destination", destination.name());
        outState.putString("parkingAltitude", parkingText);
        outState.putString("parkingUnit", parkingUnit.name());
        outState.putBoolean("showEjection", showEjection);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
