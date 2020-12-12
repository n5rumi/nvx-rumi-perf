/**
 * Copyright 2016 Neeve Research, LLC
 *
 * This product includes software developed at Neeve Research, LLC
 * (http://www.neeveresearch.com/) as well as software licenced to
 * Neeve Research, LLC under one or more contributor license agreements.
 * See the NOTICE file distributed with this work for additional information
 * regarding copyright ownership.
 *
 * Neeve Research licenses this file to you under the Apache License,
 * Version 2.0 (the "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at:
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.neeve.perf.serialization.rumi.json;

import com.neeve.pkt.PktPacket;
import com.neeve.io.IOBuffer;

import com.neeve.perf.serialization.Provider;

public class CarBenchmark implements Provider {
    private static final String MANUFACTURER;
    private static final String MODEL;
    private static final String ENG_MAN_CODE;
    private static final String VEHICLE_CODE;
    private static final int[] SOME_NUMBERS;
    private static final OptionalExtras[] EXTRAS;
    private static final String FUEL_CONSTANT;
    static {
        MANUFACTURER = "MANUFACTURER";
        MODEL = "MODEL";
        ENG_MAN_CODE = "abc";
        VEHICLE_CODE = "abcdef";
        SOME_NUMBERS = new int[] { 0, 1, 2, 3, 4 };
        EXTRAS = new OptionalExtras[] { OptionalExtras.sportsPack, OptionalExtras.sunRoof };
        FUEL_CONSTANT = "Petrol";
    }

    final private Car encodeCar;
    private int encodedLength;
    final private Car decodeCar;
    final private byte[] decodeBuffer;
    {
        encodeCar = Car.create();
        decodeCar = Car.create();
        decodeBuffer = populate(encodeCar).serializeToByteArray();
    }

    private Car populate(final Car car) {
        car.setSerialNumber(12345);
        car.setModelYear((short)2005);
        car.setAvailable(BooleanType.T);
        car.setCode(Code.A);
        car.setVehicleCode(VEHICLE_CODE);
        car.setSomeNumbers(SOME_NUMBERS);
        car.setExtras(EXTRAS);

        Engine engine = Engine.create();
        engine.setCapacity((short)4200);
        engine.setNumCylinders((byte)8);
        engine.setManufacturerCode(ENG_MAN_CODE);
        car.setEngine(engine);

        FuelFigure fuelFigure = FuelFigure.create();
        fuelFigure.setSpeed((short)30);
        fuelFigure.setMpg(35.9f);
        car.addFuelFigure(fuelFigure);
        fuelFigure = FuelFigure.create();
        fuelFigure.setSpeed((short)55);
        fuelFigure.setMpg(49.0f);
        car.addFuelFigure(fuelFigure);
        fuelFigure = FuelFigure.create();
        fuelFigure.setSpeed((short)75);
        fuelFigure.setMpg(40.0f);
        car.addFuelFigure(fuelFigure);

        PerformanceFigure performanceFigure = PerformanceFigure.create();
        performanceFigure.setOctaneRating((byte)95);
        Acceleration acceleration = Acceleration.create();
        acceleration.setMph((short)30);
        acceleration.setSeconds(4.0f);
        performanceFigure.addAcceleration(acceleration);
        acceleration = Acceleration.create();
        acceleration.setMph((short)60);
        acceleration.setSeconds(7.5f);
        performanceFigure.addAcceleration(acceleration);
        acceleration = Acceleration.create();
        acceleration.setMph((short)100);
        acceleration.setSeconds(12.2f);
        performanceFigure.addAcceleration(acceleration);
        car.addPerformanceFigure(performanceFigure);
        performanceFigure = PerformanceFigure.create();
        performanceFigure.setOctaneRating((byte)99);
        acceleration = Acceleration.create();
        acceleration.setMph((short)30);
        acceleration.setSeconds(3.8f);
        performanceFigure.addAcceleration(acceleration);
        acceleration = Acceleration.create();
        acceleration.setMph((short)60);
        acceleration.setSeconds(7.1f);
        performanceFigure.addAcceleration(acceleration);
        acceleration = Acceleration.create();
        acceleration.setMph((short)100);
        acceleration.setSeconds(11.8f);
        performanceFigure.addAcceleration(acceleration);
        car.addPerformanceFigure(performanceFigure);

        car.setManufacturer(MANUFACTURER);
        car.setModel(MODEL);
        return car;
    }

    private Car extract(final Car car) {
        car.getSerialNumber();
        car.getModelYear();
        car.getAvailable();
        car.getCode();
        car.getVehicleCode();
        for (int number: car.getSomeNumbers()) ;
        for (OptionalExtras extra: car.getExtras()) ;
        Engine engine = car.getEngine();
        engine.getCapacity();
        engine.getNumCylinders();
        engine.getManufacturerCode();
        for (FuelFigure fuelFigure: car.getFuelFigure()) {
            fuelFigure.getSpeed();
            fuelFigure.getMpg();
        }
        for (PerformanceFigure performanceFigure: car.getPerformanceFigure()) {
            performanceFigure.getOctaneRating();
            for (Acceleration acceleration: performanceFigure.getAcceleration()) {
                acceleration.getMph();
                acceleration.getSeconds();
            }
        }
        car.getManufacturer();
        car.getModel();
        return car;
    }

    @Override
    public String name() {
        return "rumi.json";
    }

    @Override
    public void prepareToEncode() {
        encodeCar.clearContent();
    }

    @Override
    public void encode() {
        encodedLength = populate(encodeCar).serializeToByteArray().length;
    }

    @Override
    public int encodedLength() {
        return encodedLength;
    }

    @Override
    public void postEncode() {
    }

    @Override
    public void prepareToDecode() {
        decodeCar.clearContent();
    }

    @Override
    public void decode() {
        decodeCar.deserializeFromByteArray(decodeBuffer);
        extract(decodeCar);
    }

    @Override
    public int decodedLength() {
        return decodeBuffer.length;
    }

    @Override
    public void postDecode() {
    }
}
