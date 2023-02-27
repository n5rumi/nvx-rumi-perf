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
package com.neeve.perf.serialization.sbe;

import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;

import org.agrona.concurrent.UnsafeBuffer;

import com.neeve.perf.serialization.Provider;
import com.neeve.perf.serialization.sbe.CarDecoder.PerformanceFiguresDecoder;
import com.neeve.perf.serialization.sbe.CarDecoder.PerformanceFiguresDecoder.AccelerationDecoder;

public class CarBenchmark implements Provider {
    private static final byte[] MANUFACTURER;
    private static final byte[] MODEL;
    private static final byte[] ENG_MAN_CODE;
    private static final byte[] VEHICLE_CODE;
    static {
        try {
            MANUFACTURER = "MANUFACTURER".getBytes(CarEncoder.manufacturerCharacterEncoding());
            MODEL = "MODEL".getBytes(CarEncoder.modelCharacterEncoding());
            ENG_MAN_CODE = "abc".getBytes(EngineEncoder.manufacturerCodeCharacterEncoding());
            VEHICLE_CODE = "abcdef".getBytes(CarEncoder.vehicleCodeCharacterEncoding());
        }
        catch (final UnsupportedEncodingException ex) {
            throw new RuntimeException(ex);
        }
    }

    final private MessageHeaderEncoder messageHeaderEncoder = new MessageHeaderEncoder();
    final private MessageHeaderDecoder messageHeaderDecoder = new MessageHeaderDecoder();
    final private CarEncoder carEncoder = new CarEncoder();
    final private CarDecoder carDecoder = new CarDecoder();
    final private UnsafeBuffer encodeBuffer = new UnsafeBuffer(ByteBuffer.allocateDirect(1024));
    final private byte[] tempBuffer = new byte[128];
    final private UnsafeBuffer decodeBuffer = new UnsafeBuffer(ByteBuffer.allocateDirect(1024));
    {
        encodeTo(decodeBuffer);
    }

    private void encodeTo(final UnsafeBuffer buffer) {
        carEncoder.wrapAndApplyHeader(buffer, 0, messageHeaderEncoder)
            .code(Model.A)
            .modelYear(2005)
            .serialNumber(12345)
            .available(BooleanType.T)
            .putVehicleCode(VEHICLE_CODE, 0);

        for (int i = 0, size = CarEncoder.someNumbersLength(); i < size; i++) {
            carEncoder.someNumbers(i, i);
        }

        carEncoder.extras().clear()
            .sportsPack(true)
            .sunRoof(true);

        carEncoder.engine().capacity(4200)
            .numCylinders((short)8)
            .putManufacturerCode(ENG_MAN_CODE, 0);

        carEncoder.fuelFiguresCount(3).next().speed(30).mpg(35.9f)
            .next().speed(55).mpg(49.0f)
            .next().speed(75).mpg(40.0f);

        final CarEncoder.PerformanceFiguresEncoder perfFigures = carEncoder.performanceFiguresCount(2);
        perfFigures.next().octaneRating((short)95)
            .accelerationCount(3).next().mph(30).seconds(4.0f)
            .next().mph(60).seconds(7.5f)
            .next().mph(100).seconds(12.2f);
        perfFigures.next().octaneRating((short)99)
            .accelerationCount(3).next().mph(30).seconds(3.8f)
            .next().mph(60).seconds(7.1f)
            .next().mph(100).seconds(11.8f);

        carEncoder.putManufacturer(MANUFACTURER, 0, MANUFACTURER.length);
        carEncoder.putModel(MODEL, 0, MODEL.length);
    }

    private void decodeFrom(final UnsafeBuffer buffer) {
        messageHeaderDecoder.wrap(buffer, 0);

        final int actingVersion = messageHeaderDecoder.version();
        final int actingBlockLength = messageHeaderDecoder.blockLength();

        carDecoder.wrap(buffer, messageHeaderDecoder.encodedLength(), actingBlockLength, actingVersion);
        carDecoder.serialNumber();
        carDecoder.modelYear();
        carDecoder.available();
        carDecoder.code();
        for (int i = 0, size = CarDecoder.someNumbersLength(); i < size; i++) {
            carDecoder.someNumbers(i);
        }
        for (int i = 0, size = CarDecoder.vehicleCodeLength(); i < size; i++) {
            carDecoder.vehicleCode(i);
        }
        final OptionalExtrasDecoder extras = carDecoder.extras();
        extras.cruiseControl();
        extras.sportsPack();
        extras.sunRoof();
        final EngineDecoder engine = carDecoder.engine();
        engine.capacity();
        engine.numCylinders();
        engine.maxRpm();
        for (int i = 0, size = EngineDecoder.manufacturerCodeLength(); i < size; i++) {
            engine.manufacturerCode(i);
        }
        engine.getFuel(tempBuffer, 0, tempBuffer.length);
        for (final CarDecoder.FuelFiguresDecoder fuelFigures: carDecoder.fuelFigures()) {
            fuelFigures.speed();
            fuelFigures.mpg();
        }
        for (final PerformanceFiguresDecoder performanceFigures: carDecoder.performanceFigures()) {
            performanceFigures.octaneRating();
            for (final AccelerationDecoder acceleration: performanceFigures.acceleration()) {
                acceleration.mph();
                acceleration.seconds();
            }
        }
        carDecoder.getManufacturer(tempBuffer, 0, tempBuffer.length);
        carDecoder.getModel(tempBuffer, 0, tempBuffer.length);
    }

    @Override
    public String name() {
        return "sbe";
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
        return carEncoder.encodedLength();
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
        return carDecoder.encodedLength();
    }

    @Override
    public void postDecode() {
    }
}
