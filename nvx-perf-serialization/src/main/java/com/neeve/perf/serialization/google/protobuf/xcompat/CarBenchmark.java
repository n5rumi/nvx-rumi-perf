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
package com.neeve.perf.serialization.google.protobuf.xcompat;

import java.io.UnsupportedEncodingException;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import com.google.protobuf.ByteString;
import com.google.protobuf.CodedInputStream;
import com.google.protobuf.CodedOutputStream;

import com.neeve.perf.serialization.Provider;

public class CarBenchmark implements Provider {
    private static final byte[] MANUFACTURER;
    private static final byte[] MODEL;
    private static final byte[] ENG_MAN_CODE;
    private static final byte[] VEHICLE_CODE;
    static {
        try {
            MANUFACTURER = "MANUFACTURER".getBytes("ISO-8859-1");
            MODEL = "MODEL".getBytes("ISO-8859-1");
            ENG_MAN_CODE = "abc".getBytes("ISO-8859-1");
            VEHICLE_CODE = "abcdef".getBytes("ISO-8859-1");
        }
        catch (final UnsupportedEncodingException ex) {
            throw new RuntimeException(ex);
        }
    }

    final private ByteBuffer encodeBuffer = ByteBuffer.allocateDirect(1024);
    final private ByteBuffer decodeBuffer = ByteBuffer.allocateDirect(1024);
    final private byte[] tempBuffer = new byte[128];
    {
        encodeBuffer.order(ByteOrder.LITTLE_ENDIAN);
        decodeBuffer.order(ByteOrder.LITTLE_ENDIAN);
        encodeTo(decodeBuffer);
    }

    private void encodeTo(final ByteBuffer buffer) {
        final Model.Car.Builder carBuilder = Model.Car.newBuilder();
        carBuilder.setXRogType(5)
            .setSerialNumber(1234)
            .setModelYear(2005)
            .setAvailable(Model.BooleanType.T)
            .setCode(Model.Code.A)
            .setVehicleCodeBytes(ByteString.copyFrom(VEHICLE_CODE));
        for (int i = 0, size = 5; i < size; i++) {
            carBuilder.addSomeNumbers(i);
        }
        carBuilder.addExtras(Model.OptionalExtras.sportsPack).addExtras(Model.OptionalExtras.sunRoof);

        final Model.Engine.Builder engineBuilder = Model.Engine.newBuilder();
        engineBuilder.setCapacity(4200)
            .setNumCylinders(8)
            .setManufacturerCodeBytes(ByteString.copyFrom(ENG_MAN_CODE));
        carBuilder.setEngine(engineBuilder.build());

        carBuilder.addFuelFigure(Model.FuelFigure.newBuilder().setSpeed(30).setMpg(35.9f).build())
            .addFuelFigure(Model.FuelFigure.newBuilder().setSpeed(55).setMpg(49.0f).build())
            .addFuelFigure(Model.FuelFigure.newBuilder().setSpeed(75).setMpg(40.0f).build());

        carBuilder.addPerformanceFigure(Model.PerformanceFigure.newBuilder().setOctaneRating(95)
                                        .addAcceleration(Model.Acceleration.newBuilder().setMph(30).setSeconds(4.0f).build())
                                        .addAcceleration(Model.Acceleration.newBuilder().setMph(60).setSeconds(7.5f).build())
                                        .addAcceleration(Model.Acceleration.newBuilder().setMph(100).setSeconds(12.2f).build())
                                        .build())
            .addPerformanceFigure(Model.PerformanceFigure.newBuilder().setOctaneRating(99)
                                  .addAcceleration(Model.Acceleration.newBuilder().setMph(30).setSeconds(3.8f).build())
                                  .addAcceleration(Model.Acceleration.newBuilder().setMph(60).setSeconds(7.1f).build())
                                  .addAcceleration(Model.Acceleration.newBuilder().setMph(100).setSeconds(11.8f).build())
                                  .build());

        carBuilder.setManufacturerBytes(ByteString.copyFrom(MANUFACTURER));
        carBuilder.setModelBytes(ByteString.copyFrom(MODEL));

        Model.Car car = carBuilder.build();
        try {
            buffer.clear();
            car.writeTo(CodedOutputStream.newInstance(buffer));
            buffer.limit(car.getSerializedSize());
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void decodeFrom(final ByteBuffer buffer) {
        try {
            Model.Car car = Model.Car.parseFrom(CodedInputStream.newInstance(buffer));
            car.getSerialNumber();
            car.getModelYear();
            car.getAvailable();
            car.getCode();
            for (int number: car.getSomeNumbersList()) ;
            car.getVehicleCodeBytes().copyTo(tempBuffer, 0);
            for (Model.OptionalExtras extra: car.getExtrasList()) ;
            Model.Engine engine = car.getEngine();
            engine.getCapacity();
            engine.getNumCylinders();
            engine.getMaxRpm();
            engine.getManufacturerCodeBytes().copyTo(tempBuffer, 0);
            engine.getFuel();
            for (Model.FuelFigure fuelFigure: car.getFuelFigureList()) {
                fuelFigure.getSpeed();
                fuelFigure.getMpg();
            }
            for (Model.PerformanceFigure performanceFigure: car.getPerformanceFigureList()) {
                performanceFigure.getOctaneRating();
                for (Model.Acceleration acceleration: performanceFigure.getAccelerationList()) {
                    acceleration.getMph();
                    acceleration.getSeconds();
                }
            }
            car.getManufacturer();
            car.getModel();
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String name() {
        return "google.protobuf.xcompat";
    }

    @Override
    public void prepareToEncode() {
    }

    @Override
    public void encode() {
        encodeTo(encodeBuffer);
    }

    @Override
    public int encodedLength() {
        return encodeBuffer.remaining();
    }

    @Override
    public void postEncode() {
    }

    @Override
    public void prepareToDecode() {
    }

    @Override
    public void decode() {
        decodeFrom(decodeBuffer);
    }

    @Override
    public int decodedLength() {
        return decodeBuffer.remaining();
    }

    @Override
    public void postDecode() {
    }
}
