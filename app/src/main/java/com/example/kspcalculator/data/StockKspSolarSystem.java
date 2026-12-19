package com.example.kspcalculator.data;

import com.example.kspcalculator.R;
import com.example.kspcalculator.model.Astronomical_Terms;
import com.example.kspcalculator.model.Celestial_Body;
import com.example.kspcalculator.model.Moon;
import com.example.kspcalculator.model.Moons;
import com.example.kspcalculator.model.Planet;
import com.example.kspcalculator.model.Planets;
import com.example.kspcalculator.model.Sun;
import com.example.kspcalculator.model.Suns;

import java.util.Arrays;
import java.util.List;

public class StockKspSolarSystem
{

    private StockKspSolarSystem()
    {

    }

    public static final Sun KERBOL = new Sun(
            "KERBOL",
            523_200f,
            1.76e25f,
            true,
            Astronomical_Terms.PLASMA,
            R.drawable.kerbol,
            17.13f,
            3.06e24f,
            -1f
    );

    public static final Moon GILLY = new Moon(
            "Gilly",
            26f,
            1.2420512e14f,
            false,
            Astronomical_Terms.TERRESTRIAL,
            false,
            false,
            true,
            R.drawable.gilly,
            0.049f,
            Planets.EVE
    );

    public static final Moon MUN = new Moon(
            "Mun",
            400f,
            9.7600236e17f,
            false,
            Astronomical_Terms.TERRESTRIAL,
            false,
            false,
            true,
            R.drawable.mun,
            1.63f,
            Planets.KERBIN
    );

    public static final Moon MINMUS = new Moon(
            "Minmus",
            120f,
            2.6457897e16f,
            false,
            Astronomical_Terms.TERRESTRIAL,
            false,
            false,
            true,
            R.drawable.minmus,
            0.491f,
            Planets.KERBIN
    );

    public static final Moon IKE = new Moon(
            "Ike",
            260f,
            2.78e17f,
            false,
            Astronomical_Terms.TERRESTRIAL,
            false,
            false,
            true,
            R.drawable.ike,
            1.1f,
            Planets.DUNA
    );

    public static final Moon LAYTHE = new Moon(
            "Laythe",
            1000f,
            2.94e19f,
            true,
            Astronomical_Terms.TERRESTRIAL,
            false,
            true,
            true,
            R.drawable.laythe,
            7.85f,
            Planets.JOOL
    );

    public static final Moon VALL = new Moon(
            "Vall",
            600f,
            3.1087655e18f,
            false,
            Astronomical_Terms.TERRESTRIAL,
            false,
            false,
            true,
            R.drawable.vall,
            2.31f,
            Planets.JOOL
    );

    public static final Moon TYLO = new Moon(
            "Tylo",
            1200f,
            4.23e19f,
            false,
            Astronomical_Terms.TERRESTRIAL,
            false,
            false,
            true,
            R.drawable.tylo,
            7.85f,
            Planets.JOOL
    );

    public static final Moon BOP = new Moon(
            "Bop",
            130f,
            3.73e16f,
            false,
            Astronomical_Terms.TERRESTRIAL,
            false,
            false,
            true,
            R.drawable.bop,
            0.59f,
            Planets.JOOL
    );

    public static final Moon POL = new Moon(
            "Pol",
            88f,
            1.0813507e16f,
            false,
            Astronomical_Terms.TERRESTRIAL,
            false,
            false,
            true,
            R.drawable.pol,
            0.373f,
            Planets.JOOL
    );

    // --- Planets (Planet extends Celestial_Body in your improved design) ---
    public static final Planet MOHO = new Planet(
            "Moho",
            500f,
            2.5263617e18f,
            false,
            Astronomical_Terms.TERRESTRIAL,
            false,
            false,
            true,
            R.drawable.moho,
            2.70f,
            Suns.KERBOL,
            null
    );

    public static final Planet EVE = new Planet(
            "Eve",
            1400f,
            1.2244127e20f,
            true,
            Astronomical_Terms.TERRESTRIAL,
            false, true, true,
            R.drawable.eve,
            16.7f,
            Suns.KERBOL,
            Arrays.asList(Moons.GILLY)
    );

    public static final Planet KERBIN = new Planet(
            "Kerbin",
            1200f,
            5.2915793e19f,
            true,
            Astronomical_Terms.TERRESTRIAL,
            true, true, true,
            R.drawable.kerbin,
            9.81f,
            Suns.KERBOL,
            Arrays.asList(Moons.MUN, Moons.MINMUS)
    );

    public static final Planet DUNA = new Planet(
            "Duna",
            640f,
            4.5154812e18f,
            true,
            Astronomical_Terms.TERRESTRIAL,
            false, false, true,
            R.drawable.duna,
            2.94f,
            Suns.KERBOL,
            Arrays.asList(Moons.IKE)
    );

    public static final Planet DRES = new Planet(
            "Dres",
            276f,
            3.22e17f,
            false,
            Astronomical_Terms.TERRESTRIAL,
            false, false, true,
            R.drawable.dres,
            1.13f,
            Suns.KERBOL,
            null
    );

    public static final Planet JOOL = new Planet(
            "Jool",
            12000f,
            4.2332127e21f,
            true,
            Astronomical_Terms.GASEOUS,
            false, false, false,
            R.drawable.jool,
            7.85f,
            Suns.KERBOL,
            Arrays.asList(Moons.LAYTHE, Moons.VALL, Moons.TYLO, Moons.BOP, Moons.POL)
    );

    public static final Planet EELOO = new Planet(
            "Eeloo",
            420f,
            1.11492e18f,
            false,
            Astronomical_Terms.TERRESTRIAL,
            false, false, true,
            R.drawable.eeloo,
            1.69f,
            Suns.KERBOL,
            null
    );


    // Convenience list for iteration
    public static final List<Moon> ALL_MOONS = Arrays.asList(GILLY, MUN, MINMUS, IKE, LAYTHE, VALL, TYLO, BOP, POL);

    // Convenience list if you want to iterate all planets
    public static final List<Planet> ALL_PLANETS = Arrays.asList(MOHO, EVE, KERBIN, DUNA, DRES, JOOL, EELOO);

    public static final List<Sun> ALL_SUNS = Arrays.asList(KERBOL);

    public static final List<Celestial_Body> Stock_Solar_System = Arrays.asList(
            KERBOL,
            MOHO,
            EVE, GILLY,
            KERBIN, MUN, MINMUS,
            DUNA, IKE,
            DRES,
            JOOL, LAYTHE, VALL, TYLO, BOP, POL,
            EELOO
    );
}
