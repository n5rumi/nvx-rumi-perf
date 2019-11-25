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
package com.neeve.perf.messages;

import java.util.Random;
import java.util.Date;

import com.neeve.adm.*;
import com.neeve.ods.IStoreObjectFactory;
import com.neeve.ods.StoreObjectFactoryRegistry;
import com.neeve.rog.*;
import com.neeve.sma.MessageViewFactory;
import com.neeve.sma.MessageViewFactoryRegistry;
import com.neeve.sto.StoTypeFactory;
import com.neeve.sto.StoTypeFactoryRegistry;

final public class MessageCreator {
    final private static Random random = new Random(System.currentTimeMillis());

    public static final void registerFactories(final AdmEncodingType encodingType) {
        switch (encodingType) {
            case Json:
                registerFactory(new com.neeve.perf.messages.json.MessageFactory());
                break;
            case Protobuf:
                registerFactory(new com.neeve.perf.messages.proto.MessageFactory());
                break;
            case Xbuf:
                registerFactory(new com.neeve.perf.messages.xbuf.MessageFactory());
                break;
            case Quark:
                registerFactory(new com.neeve.perf.messages.quark.MessageFactory());
                break;
            default:
                break;
        }
    }

    public static final void registerFactory(Object factory) {
        if (factory instanceof MessageViewFactory) {
            MessageViewFactoryRegistry.getInstance().registerMessageViewFactory((MessageViewFactory)factory);
        }
        if (factory instanceof IStoreObjectFactory) {
            StoreObjectFactoryRegistry.getInstance().registerObjectFactory((IStoreObjectFactory)factory);
        }
        if (factory instanceof StoTypeFactory) {
            StoTypeFactoryRegistry.getInstance().registerTypeFactory((StoTypeFactory)factory);
        }
    }

    final private static IRogMessage create1FieldMessage(final int pctPopulate, final AdmEncodingType encodingType, final boolean sparse) {
        switch (encodingType) {
            case Quark:
                {
                    com.neeve.perf.messages.quark.Fixlen1FieldMessage message = com.neeve.perf.messages.quark.Fixlen1FieldMessage.create();
                    if (sparse) {
                        throw new UnsupportedOperationException("Sparse interest support is not currently supported");
                    }
                    int numFields = (pctPopulate * 1) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    return message;
                }

            case Xbuf:
                {
                    com.neeve.perf.messages.xbuf.Fixlen1FieldMessage message = com.neeve.perf.messages.xbuf.Fixlen1FieldMessage.create();
                    if (sparse) {
                        throw new UnsupportedOperationException("Sparse interest support is not currently supported");
                    }
                    int numFields = (pctPopulate * 1) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    return message;
                }

            case Json:
                {
                    com.neeve.perf.messages.json.Fixlen1FieldMessage message = com.neeve.perf.messages.json.Fixlen1FieldMessage.create();
                    int numFields = (pctPopulate * 1) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    return message;
                }

            case Protobuf:
                {
                    com.neeve.perf.messages.proto.Fixlen1FieldMessage message = com.neeve.perf.messages.proto.Fixlen1FieldMessage.create();
                    int numFields = (pctPopulate * 1) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    return message;
                }

            default:
                return null;
        }
    }

    final private static IRogMessage create2FieldMessage(final int pctPopulate, final AdmEncodingType encodingType, final boolean sparse) {
        switch (encodingType) {
            case Quark:
                {
                    com.neeve.perf.messages.quark.Fixlen2FieldMessage message = com.neeve.perf.messages.quark.Fixlen2FieldMessage.create();
                    if (sparse) {
                        throw new UnsupportedOperationException("Sparse interest support is not currently supported");
                    }
                    int numFields = (pctPopulate * 2) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField2(100);
                    }
                    return message;
                }

            case Xbuf:
                {
                    com.neeve.perf.messages.xbuf.Fixlen2FieldMessage message = com.neeve.perf.messages.xbuf.Fixlen2FieldMessage.create();
                    if (sparse) {
                        throw new UnsupportedOperationException("Sparse interest support is not currently supported");
                    }
                    int numFields = (pctPopulate * 2) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField2(100);
                    }
                    return message;
                }

            case Json:
                {
                    com.neeve.perf.messages.json.Fixlen2FieldMessage message = com.neeve.perf.messages.json.Fixlen2FieldMessage.create();
                    int numFields = (pctPopulate * 2) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField2(100);
                    }
                    return message;
                }

            case Protobuf:
                {
                    com.neeve.perf.messages.proto.Fixlen2FieldMessage message = com.neeve.perf.messages.proto.Fixlen2FieldMessage.create();
                    int numFields = (pctPopulate * 2) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField2(100);
                    }
                    return message;
                }

            default:
                return null;
        }
    }

    final private static IRogMessage create4FieldMessage(final int pctPopulate, final AdmEncodingType encodingType, final boolean sparse) {
        switch (encodingType) {
            case Quark:
                {
                    com.neeve.perf.messages.quark.Fixlen4FieldMessage message = com.neeve.perf.messages.quark.Fixlen4FieldMessage.create();
                    if (sparse) {
                        throw new UnsupportedOperationException("Sparse interest support is not currently supported");
                    }
                    int numFields = (pctPopulate * 4) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField2(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField3(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField4(100);
                    }
                    return message;
                }

            case Xbuf:
                {
                    com.neeve.perf.messages.xbuf.Fixlen4FieldMessage message = com.neeve.perf.messages.xbuf.Fixlen4FieldMessage.create();
                    if (sparse) {
                        throw new UnsupportedOperationException("Sparse interest support is not currently supported");
                    }
                    int numFields = (pctPopulate * 4) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField2(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField3(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField4(100);
                    }
                    return message;
                }

            case Json:
                {
                    com.neeve.perf.messages.json.Fixlen4FieldMessage message = com.neeve.perf.messages.json.Fixlen4FieldMessage.create();
                    int numFields = (pctPopulate * 4) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField2(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField3(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField4(100);
                    }
                    return message;
                }

            case Protobuf:
                {
                    com.neeve.perf.messages.proto.Fixlen4FieldMessage message = com.neeve.perf.messages.proto.Fixlen4FieldMessage.create();
                    int numFields = (pctPopulate * 4) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField2(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField3(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField4(100);
                    }
                    return message;
                }

            default:
                return null;
        }
    }

    final private static IRogMessage create8FieldMessage(final int pctPopulate, final AdmEncodingType encodingType, final boolean sparse) {
        switch (encodingType) {
            case Quark:
                {
                    com.neeve.perf.messages.quark.Fixlen8FieldMessage message = com.neeve.perf.messages.quark.Fixlen8FieldMessage.create();
                    if (sparse) {
                        throw new UnsupportedOperationException("Sparse interest support is not currently supported");
                    }
                    int numFields = (pctPopulate * 8) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField2(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField3(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField4(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField5(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField6(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField7(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField8(100);
                    }
                    return message;
                }

            case Xbuf:
                {
                    com.neeve.perf.messages.xbuf.Fixlen8FieldMessage message = com.neeve.perf.messages.xbuf.Fixlen8FieldMessage.create();
                    if (sparse) {
                        throw new UnsupportedOperationException("Sparse interest support is not currently supported");
                    }
                    int numFields = (pctPopulate * 8) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField2(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField3(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField4(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField5(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField6(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField7(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField8(100);
                    }
                    return message;
                }

            case Json:
                {
                    com.neeve.perf.messages.json.Fixlen8FieldMessage message = com.neeve.perf.messages.json.Fixlen8FieldMessage.create();
                    int numFields = (pctPopulate * 8) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField2(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField3(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField4(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField5(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField6(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField7(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField8(100);
                    }
                    return message;
                }

            case Protobuf:
                {
                    com.neeve.perf.messages.proto.Fixlen8FieldMessage message = com.neeve.perf.messages.proto.Fixlen8FieldMessage.create();
                    int numFields = (pctPopulate * 8) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField2(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField3(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField4(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField5(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField6(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField7(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField8(100);
                    }
                    return message;
                }

            default:
                return null;
        }
    }

    final private static IRogMessage create16FieldMessage(final int pctPopulate, final AdmEncodingType encodingType, final boolean sparse) {
        switch (encodingType) {
            case Quark:
                {
                    com.neeve.perf.messages.quark.Fixlen16FieldMessage message = com.neeve.perf.messages.quark.Fixlen16FieldMessage.create();
                    if (sparse) {
                        throw new UnsupportedOperationException("Sparse interest support is not currently supported");
                    }
                    int numFields = (pctPopulate * 16) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField2(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField3(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField4(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField5(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField6(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField7(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField8(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField9(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField10(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField11(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField12(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField13(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField14(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField15(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField16(100);
                    }
                    return message;
                }

            case Xbuf:
                {
                    com.neeve.perf.messages.xbuf.Fixlen16FieldMessage message = com.neeve.perf.messages.xbuf.Fixlen16FieldMessage.create();
                    if (sparse) {
                        throw new UnsupportedOperationException("Sparse interest support is not currently supported");
                    }
                    int numFields = (pctPopulate * 16) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField2(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField3(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField4(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField5(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField6(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField7(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField8(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField9(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField10(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField11(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField12(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField13(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField14(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField15(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField16(100);
                    }
                    return message;
                }

            case Json:
                {
                    com.neeve.perf.messages.json.Fixlen16FieldMessage message = com.neeve.perf.messages.json.Fixlen16FieldMessage.create();
                    int numFields = (pctPopulate * 16) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField2(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField3(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField4(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField5(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField6(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField7(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField8(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField9(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField10(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField11(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField12(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField13(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField14(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField15(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField16(100);
                    }
                    return message;
                }

            case Protobuf:
                {
                    com.neeve.perf.messages.proto.Fixlen16FieldMessage message = com.neeve.perf.messages.proto.Fixlen16FieldMessage.create();
                    int numFields = (pctPopulate * 16) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField2(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField3(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField4(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField5(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField6(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField7(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField8(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField9(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField10(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField11(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField12(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField13(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField14(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField15(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField16(100);
                    }
                    return message;
                }

            default:
                return null;
        }
    }

    final private static IRogMessage create32FieldMessage(final int pctPopulate, final AdmEncodingType encodingType, final boolean sparse) {
        switch (encodingType) {
            case Quark:
                {
                    com.neeve.perf.messages.quark.Fixlen32FieldMessage message = com.neeve.perf.messages.quark.Fixlen32FieldMessage.create();
                    if (sparse) {
                        throw new UnsupportedOperationException("Sparse interest support is not currently supported");
                    }
                    int numFields = (pctPopulate * 32) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField2(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField3(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField4(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField5(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField6(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField7(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField8(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField9(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField10(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField11(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField12(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField13(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField14(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField15(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField16(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField17(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField18(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField19(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField20(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField21(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField22(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField23(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField24(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField25(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField26(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField27(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField28(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField29(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField30(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField31(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField32(100);
                    }
                    return message;
                }

            case Xbuf:
                {
                    com.neeve.perf.messages.xbuf.Fixlen32FieldMessage message = com.neeve.perf.messages.xbuf.Fixlen32FieldMessage.create();
                    if (sparse) {
                        throw new UnsupportedOperationException("Sparse interest support is not currently supported");
                    }
                    int numFields = (pctPopulate * 32) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField2(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField3(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField4(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField5(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField6(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField7(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField8(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField9(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField10(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField11(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField12(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField13(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField14(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField15(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField16(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField17(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField18(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField19(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField20(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField21(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField22(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField23(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField24(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField25(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField26(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField27(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField28(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField29(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField30(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField31(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField32(100);
                    }
                    return message;
                }

            case Json:
                {
                    com.neeve.perf.messages.json.Fixlen32FieldMessage message = com.neeve.perf.messages.json.Fixlen32FieldMessage.create();
                    int numFields = (pctPopulate * 32) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField2(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField3(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField4(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField5(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField6(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField7(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField8(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField9(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField10(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField11(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField12(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField13(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField14(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField15(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField16(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField17(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField18(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField19(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField20(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField21(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField22(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField23(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField24(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField25(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField26(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField27(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField28(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField29(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField30(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField31(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField32(100);
                    }
                    return message;
                }

            case Protobuf:
                {
                    com.neeve.perf.messages.proto.Fixlen32FieldMessage message = com.neeve.perf.messages.proto.Fixlen32FieldMessage.create();
                    int numFields = (pctPopulate * 32) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField2(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField3(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField4(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField5(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField6(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField7(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField8(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField9(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField10(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField11(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField12(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField13(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField14(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField15(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField16(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField17(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField18(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField19(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField20(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField21(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField22(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField23(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField24(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField25(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField26(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField27(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField28(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField29(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField30(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField31(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField32(100);
                    }
                    return message;
                }

            default:
                return null;
        }
    }

    final private static IRogMessage create64FieldMessage(final int pctPopulate, final AdmEncodingType encodingType, final boolean sparse) {
        switch (encodingType) {
            case Quark:
                {
                    com.neeve.perf.messages.quark.Fixlen64FieldMessage message = com.neeve.perf.messages.quark.Fixlen64FieldMessage.create();
                    if (sparse) {
                        throw new UnsupportedOperationException("Sparse interest support is not currently supported");
                    }
                    int numFields = (pctPopulate * 64) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField2(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField3(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField4(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField5(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField6(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField7(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField8(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField9(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField10(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField11(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField12(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField13(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField14(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField15(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField16(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField17(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField18(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField19(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField20(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField21(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField22(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField23(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField24(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField25(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField26(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField27(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField28(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField29(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField30(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField31(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField32(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField33(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField34(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField35(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField36(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField37(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField38(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField39(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField40(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField41(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField42(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField43(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField44(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField45(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField46(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField47(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField48(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField49(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField50(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField51(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField52(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField53(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField54(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField55(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField56(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField57(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField58(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField59(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField60(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField61(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField62(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField63(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField64(100);
                    }
                    return message;
                }

            case Xbuf:
                {
                    com.neeve.perf.messages.xbuf.Fixlen64FieldMessage message = com.neeve.perf.messages.xbuf.Fixlen64FieldMessage.create();
                    if (sparse) {
                        throw new UnsupportedOperationException("Sparse interest support is not currently supported");
                    }
                    int numFields = (pctPopulate * 64) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField2(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField3(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField4(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField5(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField6(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField7(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField8(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField9(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField10(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField11(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField12(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField13(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField14(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField15(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField16(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField17(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField18(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField19(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField20(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField21(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField22(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField23(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField24(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField25(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField26(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField27(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField28(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField29(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField30(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField31(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField32(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField33(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField34(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField35(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField36(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField37(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField38(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField39(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField40(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField41(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField42(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField43(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField44(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField45(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField46(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField47(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField48(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField49(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField50(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField51(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField52(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField53(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField54(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField55(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField56(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField57(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField58(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField59(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField60(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField61(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField62(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField63(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField64(100);
                    }
                    return message;
                }

            case Json:
                {
                    com.neeve.perf.messages.json.Fixlen64FieldMessage message = com.neeve.perf.messages.json.Fixlen64FieldMessage.create();
                    int numFields = (pctPopulate * 64) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField2(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField3(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField4(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField5(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField6(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField7(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField8(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField9(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField10(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField11(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField12(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField13(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField14(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField15(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField16(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField17(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField18(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField19(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField20(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField21(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField22(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField23(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField24(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField25(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField26(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField27(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField28(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField29(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField30(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField31(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField32(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField33(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField34(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField35(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField36(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField37(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField38(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField39(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField40(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField41(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField42(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField43(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField44(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField45(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField46(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField47(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField48(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField49(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField50(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField51(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField52(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField53(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField54(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField55(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField56(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField57(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField58(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField59(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField60(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField61(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField62(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField63(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField64(100);
                    }
                    return message;
                }

            case Protobuf:
                {
                    com.neeve.perf.messages.proto.Fixlen64FieldMessage message = com.neeve.perf.messages.proto.Fixlen64FieldMessage.create();
                    int numFields = (pctPopulate * 64) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField2(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField3(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField4(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField5(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField6(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField7(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField8(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField9(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField10(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField11(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField12(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField13(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField14(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField15(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField16(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField17(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField18(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField19(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField20(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField21(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField22(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField23(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField24(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField25(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField26(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField27(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField28(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField29(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField30(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField31(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField32(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField33(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField34(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField35(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField36(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField37(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField38(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField39(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField40(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField41(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField42(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField43(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField44(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField45(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField46(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField47(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField48(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField49(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField50(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField51(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField52(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField53(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField54(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField55(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField56(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField57(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField58(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField59(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField60(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField61(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField62(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField63(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField64(100);
                    }
                    return message;
                }

            default:
                return null;
        }
    }

    final private static IRogMessage create128FieldMessage(final int pctPopulate, final AdmEncodingType encodingType, final boolean sparse) {
        switch (encodingType) {
            case Quark:
                {
                    com.neeve.perf.messages.quark.Fixlen128FieldMessage message = com.neeve.perf.messages.quark.Fixlen128FieldMessage.create();
                    if (sparse) {
                        throw new UnsupportedOperationException("Sparse interest support is not currently supported");
                    }
                    int numFields = (pctPopulate * 128) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField2(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField3(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField4(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField5(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField6(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField7(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField8(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField9(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField10(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField11(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField12(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField13(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField14(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField15(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField16(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField17(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField18(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField19(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField20(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField21(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField22(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField23(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField24(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField25(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField26(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField27(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField28(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField29(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField30(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField31(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField32(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField33(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField34(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField35(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField36(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField37(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField38(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField39(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField40(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField41(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField42(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField43(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField44(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField45(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField46(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField47(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField48(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField49(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField50(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField51(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField52(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField53(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField54(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField55(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField56(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField57(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField58(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField59(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField60(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField61(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField62(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField63(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField64(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField65(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField66(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField67(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField68(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField69(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField70(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField71(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField72(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField73(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField74(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField75(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField76(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField77(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField78(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField79(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField80(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField81(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField82(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField83(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField84(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField85(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField86(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField87(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField88(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField89(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField90(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField91(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField92(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField93(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField94(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField95(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField96(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField97(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField98(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField99(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField100(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField101(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField102(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField103(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField104(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField105(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField106(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField107(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField108(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField109(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField110(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField111(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField112(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField113(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField114(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField115(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField116(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField117(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField118(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField119(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField120(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField121(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField122(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField123(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField124(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField125(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField126(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField127(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField128(100);
                    }
                    return message;
                }

            case Xbuf:
                {
                    com.neeve.perf.messages.xbuf.Fixlen128FieldMessage message = com.neeve.perf.messages.xbuf.Fixlen128FieldMessage.create();
                    if (sparse) {
                        throw new UnsupportedOperationException("Sparse interest support is not currently supported");
                    }
                    int numFields = (pctPopulate * 128) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField2(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField3(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField4(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField5(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField6(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField7(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField8(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField9(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField10(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField11(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField12(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField13(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField14(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField15(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField16(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField17(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField18(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField19(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField20(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField21(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField22(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField23(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField24(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField25(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField26(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField27(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField28(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField29(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField30(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField31(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField32(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField33(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField34(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField35(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField36(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField37(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField38(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField39(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField40(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField41(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField42(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField43(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField44(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField45(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField46(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField47(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField48(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField49(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField50(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField51(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField52(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField53(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField54(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField55(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField56(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField57(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField58(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField59(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField60(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField61(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField62(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField63(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField64(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField65(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField66(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField67(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField68(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField69(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField70(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField71(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField72(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField73(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField74(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField75(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField76(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField77(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField78(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField79(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField80(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField81(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField82(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField83(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField84(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField85(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField86(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField87(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField88(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField89(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField90(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField91(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField92(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField93(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField94(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField95(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField96(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField97(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField98(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField99(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField100(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField101(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField102(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField103(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField104(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField105(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField106(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField107(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField108(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField109(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField110(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField111(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField112(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField113(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField114(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField115(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField116(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField117(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField118(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField119(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField120(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField121(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField122(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField123(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField124(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField125(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField126(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField127(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField128(100);
                    }
                    return message;
                }

            case Json:
                {
                    com.neeve.perf.messages.json.Fixlen128FieldMessage message = com.neeve.perf.messages.json.Fixlen128FieldMessage.create();
                    int numFields = (pctPopulate * 128) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField2(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField3(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField4(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField5(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField6(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField7(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField8(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField9(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField10(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField11(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField12(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField13(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField14(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField15(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField16(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField17(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField18(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField19(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField20(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField21(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField22(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField23(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField24(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField25(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField26(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField27(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField28(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField29(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField30(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField31(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField32(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField33(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField34(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField35(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField36(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField37(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField38(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField39(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField40(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField41(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField42(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField43(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField44(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField45(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField46(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField47(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField48(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField49(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField50(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField51(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField52(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField53(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField54(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField55(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField56(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField57(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField58(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField59(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField60(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField61(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField62(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField63(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField64(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField65(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField66(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField67(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField68(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField69(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField70(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField71(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField72(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField73(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField74(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField75(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField76(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField77(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField78(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField79(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField80(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField81(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField82(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField83(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField84(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField85(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField86(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField87(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField88(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField89(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField90(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField91(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField92(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField93(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField94(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField95(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField96(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField97(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField98(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField99(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField100(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField101(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField102(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField103(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField104(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField105(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField106(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField107(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField108(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField109(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField110(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField111(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField112(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField113(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField114(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField115(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField116(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField117(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField118(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField119(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField120(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField121(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField122(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField123(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField124(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField125(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField126(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField127(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField128(100);
                    }
                    return message;
                }

            case Protobuf:
                {
                    com.neeve.perf.messages.proto.Fixlen128FieldMessage message = com.neeve.perf.messages.proto.Fixlen128FieldMessage.create();
                    int numFields = (pctPopulate * 128) / 100;
                    if (numFields-- >= 0) {
                        message.setField1(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField2(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField3(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField4(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField5(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField6(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField7(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField8(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField9(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField10(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField11(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField12(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField13(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField14(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField15(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField16(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField17(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField18(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField19(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField20(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField21(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField22(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField23(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField24(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField25(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField26(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField27(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField28(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField29(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField30(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField31(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField32(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField33(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField34(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField35(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField36(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField37(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField38(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField39(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField40(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField41(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField42(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField43(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField44(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField45(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField46(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField47(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField48(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField49(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField50(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField51(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField52(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField53(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField54(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField55(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField56(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField57(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField58(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField59(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField60(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField61(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField62(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField63(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField64(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField65(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField66(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField67(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField68(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField69(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField70(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField71(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField72(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField73(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField74(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField75(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField76(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField77(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField78(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField79(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField80(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField81(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField82(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField83(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField84(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField85(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField86(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField87(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField88(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField89(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField90(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField91(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField92(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField93(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField94(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField95(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField96(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField97(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField98(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField99(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField100(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField101(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField102(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField103(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField104(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField105(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField106(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField107(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField108(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField109(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField110(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField111(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField112(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField113(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField114(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField115(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField116(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField117(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField118(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField119(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField120(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField121(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField122(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField123(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField124(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField125(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField126(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField127(100);
                    }
                    if (numFields-- >= 0) {
                        message.setField128(100);
                    }
                    return message;
                }

            default:
                return null;
        }
    }

    final private static IRogMessage createOrderEvent99Message(final AdmEncodingType encodingType, final boolean sparse) {
        switch (encodingType) {
            case Xbuf:
                {
                    com.neeve.perf.messages.xbuf.OrderEventAllOptionalOrderAsBuiltStringsAsIs message = com.neeve.perf.messages.xbuf.OrderEventAllOptionalOrderAsBuiltStringsAsIs.create();
                    if (sparse) {
                        throw new UnsupportedOperationException("Sparse interest support is not currently supported");
                    }
                    final Date ts = new Date();
                    message.setSide(com.neeve.perf.messages.xbuf.CharEnum.Value2);
                    message.setLastQty(10000);
                    message.setPositionAccount("9301152519099");
                    message.setOrderQty(random.nextInt(1000000) + 100000);
                    message.setCumQty(message.getOrderQty() / 2);
                    message.setAvgPx(150.0);
                    message.setText("BUY NVX");
                    message.setOrderID("123456789012345");
                    message.setOrdStatus(com.neeve.perf.messages.xbuf.CharEnum.Value2);
                    message.setListID("123456789012345");
                    message.setComplianceID("123456789012345");
                    message.setLegalEntity(com.neeve.perf.messages.xbuf.StringEnum.Value2);
                    message.setCurrency("USD");
                    message.setExpireTime(ts);
                    message.setLeavesQty(5000);
                    message.setSentQty(10000);
                    message.setOpenQty(10000);
                    message.setSecurityID("ABC");
                    message.setSecurityIDSource(com.neeve.perf.messages.xbuf.StringEnum.Value2);
                    message.setSecurityAltID("IBM");
                    message.setSecurityAltIDSource(com.neeve.perf.messages.xbuf.StringEnum.Value2);
                    message.setOrdType(com.neeve.perf.messages.xbuf.CharEnum.Value2);
                    message.setClientID("123456789012345");
                    message.setEnteringTrader("PumaSimulator");
                    message.setStrikePrice(102.0);
                    message.setCreateTime(ts);
                    message.setMaxFloor(92.0);
                    message.setTransactTime(ts);
                    message.setPortfolioType(com.neeve.perf.messages.xbuf.IntEnum.Value2);
                    message.setOrderCapacity(com.neeve.perf.messages.xbuf.CharEnum.Value2);
                    message.setOrderEventReason(com.neeve.perf.messages.xbuf.IntEnum.Value2);
                    message.setCmtdCrossQty(42.0);
                    message.setExecutePricedSum(36.0);
                    message.setExDestination("NYSE");
                    message.setOwningTrader("Nobody");
                    message.setInClOrdID(message.getOrderID());
                    message.setParentChildType(com.neeve.perf.messages.xbuf.CharEnum.Value2);
                    return message;
                }

            case Json:
                {
                    com.neeve.perf.messages.json.OrderEvent message = com.neeve.perf.messages.json.OrderEvent.create();
                    final Date ts = new Date();
                    message.setSide(com.neeve.perf.messages.json.CharEnum.Value2);
                    message.setLastQty(10000);
                    message.setPositionAccount("9301152519099");
                    message.setOrderQty(random.nextInt(1000000) + 100000);
                    message.setCumQty(message.getOrderQty() / 2);
                    message.setAvgPx(150.0);
                    message.setText("BUY NVX");
                    message.setOrderID("123456789012345");
                    message.setOrdStatus(com.neeve.perf.messages.json.CharEnum.Value2);
                    message.setListID("123456789012345");
                    message.setComplianceID("123456789012345");
                    message.setLegalEntity(com.neeve.perf.messages.json.StringEnum.Value2);
                    message.setCurrency("USD");
                    message.setExpireTime(ts);
                    message.setLeavesQty(5000);
                    message.setSentQty(10000);
                    message.setOpenQty(10000);
                    message.setSecurityID("ABC");
                    message.setSecurityIDSource(com.neeve.perf.messages.json.StringEnum.Value2);
                    message.setSecurityAltID("IBM");
                    message.setSecurityAltIDSource(com.neeve.perf.messages.json.StringEnum.Value2);
                    message.setOrdType(com.neeve.perf.messages.json.CharEnum.Value2);
                    message.setClientID("123456789012345");
                    message.setEnteringTrader("PumaSimulator");
                    message.setStrikePrice(102.0);
                    message.setCreateTime(ts);
                    message.setMaxFloor(92.0);
                    message.setTransactTime(ts);
                    message.setPortfolioType(com.neeve.perf.messages.json.IntEnum.Value2);
                    message.setOrderCapacity(com.neeve.perf.messages.json.CharEnum.Value2);
                    message.setOrderEventReason(com.neeve.perf.messages.json.IntEnum.Value2);
                    message.setCmtdCrossQty(42.0);
                    message.setExecutePricedSum(36.0);
                    message.setExDestination("NYSE");
                    message.setOwningTrader("Nobody");
                    message.setInClOrdID(message.getOrderID());
                    message.setParentChildType(com.neeve.perf.messages.json.CharEnum.Value2);
                    return message;
                }

            case Protobuf:
                {
                    com.neeve.perf.messages.proto.OrderEvent message = com.neeve.perf.messages.proto.OrderEvent.create();
                    final Date ts = new Date();
                    message.setSide(com.neeve.perf.messages.proto.CharEnum.Value2);
                    message.setLastQty(10000);
                    message.setPositionAccount("9301152519099");
                    message.setOrderQty(random.nextInt(1000000) + 100000);
                    message.setCumQty(message.getOrderQty() / 2);
                    message.setAvgPx(150.0);
                    message.setText("BUY NVX");
                    message.setOrderID("123456789012345");
                    message.setOrdStatus(com.neeve.perf.messages.proto.CharEnum.Value2);
                    message.setListID("123456789012345");
                    message.setComplianceID("123456789012345");
                    message.setLegalEntity(com.neeve.perf.messages.proto.StringEnum.Value2);
                    message.setCurrency("USD");
                    message.setExpireTime(ts);
                    message.setLeavesQty(5000);
                    message.setSentQty(10000);
                    message.setOpenQty(10000);
                    message.setSecurityID("ABC");
                    message.setSecurityIDSource(com.neeve.perf.messages.proto.StringEnum.Value2);
                    message.setSecurityAltID("IBM");
                    message.setSecurityAltIDSource(com.neeve.perf.messages.proto.StringEnum.Value2);
                    message.setOrdType(com.neeve.perf.messages.proto.CharEnum.Value2);
                    message.setClientID("123456789012345");
                    message.setEnteringTrader("PumaSimulator");
                    message.setStrikePrice(102.0);
                    message.setCreateTime(ts);
                    message.setMaxFloor(92.0);
                    message.setTransactTime(ts);
                    message.setPortfolioType(com.neeve.perf.messages.proto.IntEnum.Value2);
                    message.setOrderCapacity(com.neeve.perf.messages.proto.CharEnum.Value2);
                    message.setOrderEventReason(com.neeve.perf.messages.proto.IntEnum.Value2);
                    message.setCmtdCrossQty(42.0);
                    message.setExecutePricedSum(36.0);
                    message.setExDestination("NYSE");
                    message.setOwningTrader("Nobody");
                    message.setInClOrdID(message.getOrderID());
                    message.setParentChildType(com.neeve.perf.messages.proto.CharEnum.Value2);
                    return message;
                }

            default:
                return null;
        }
    }

    final private static IRogMessage createOrderEvent100Message(final AdmEncodingType encodingType, final boolean sparse) {
        switch (encodingType) {
            case Xbuf:
                {
                    com.neeve.perf.messages.xbuf.OrderEventPopulatedFixlenAsRequiredOrderOptimizedStringsAsIs message = com.neeve.perf.messages.xbuf.OrderEventPopulatedFixlenAsRequiredOrderOptimizedStringsAsIs.create();
                    if (sparse) {
                        throw new UnsupportedOperationException("Sparse interest support is not currently supported");
                    }
                    final Date ts = new Date();
                    message.setSide(com.neeve.perf.messages.xbuf.CharEnum.Value2);
                    message.setLastQty(10000);
                    message.setPositionAccount("9301152519099");
                    message.setOrderQty(random.nextInt(1000000) + 100000);
                    message.setCumQty(message.getOrderQty() / 2);
                    message.setAvgPx(150.0);
                    message.setText("BUY NVX");
                    message.setOrderID("123456789012345");
                    message.setOrdStatus(com.neeve.perf.messages.xbuf.CharEnum.Value2);
                    message.setListID("123456789012345");
                    message.setComplianceID("123456789012345");
                    message.setLegalEntity(com.neeve.perf.messages.xbuf.StringEnum.Value2);
                    message.setCurrency("USD");
                    message.setExpireTime(ts);
                    message.setLeavesQty(5000);
                    message.setSentQty(10000);
                    message.setOpenQty(10000);
                    message.setSecurityID("ABC");
                    message.setSecurityIDSource(com.neeve.perf.messages.xbuf.StringEnum.Value2);
                    message.setSecurityAltID("IBM");
                    message.setSecurityAltIDSource(com.neeve.perf.messages.xbuf.StringEnum.Value2);
                    message.setOrdType(com.neeve.perf.messages.xbuf.CharEnum.Value2);
                    message.setClientID("_NONE_");
                    message.setEnteringTrader("PumaSimulator");
                    message.setStrikePrice(102.0);
                    message.setCreateTime(ts);
                    message.setMaxFloor(92.0);
                    message.setTransactTime(ts);
                    message.setPortfolioType(com.neeve.perf.messages.xbuf.IntEnum.Value2);
                    message.setOrderCapacity(com.neeve.perf.messages.xbuf.CharEnum.Value2);
                    message.setOrderEventReason(com.neeve.perf.messages.xbuf.IntEnum.Value2);
                    message.setCmtdCrossQty(42.0);
                    message.setExecutePricedSum(36.0);
                    message.setExDestination("NYSE");
                    message.setOwningTrader("Nobody");
                    message.setInClOrdID(message.getOrderID());
                    message.setParentChildType(com.neeve.perf.messages.xbuf.CharEnum.Value2);
                    return message;
                }

            default:
                return null;
        }
    }

    final private static IRogMessage createOrderEvent101Message(final AdmEncodingType encodingType, final boolean sparse) {
        switch (encodingType) {
            case Xbuf:
                {
                    com.neeve.perf.messages.xbuf.OrderEventPopulatedFixlenAsRequiredOrderOptimizedStringsAsFixlen message = com.neeve.perf.messages.xbuf.OrderEventPopulatedFixlenAsRequiredOrderOptimizedStringsAsFixlen.create();
                    if (sparse) {
                        throw new UnsupportedOperationException("Sparse interest support is not currently supported");
                    }
                    final Date ts = new Date();
                    message.setSide(com.neeve.perf.messages.xbuf.CharEnum.Value2);
                    message.setLastQty(10000);
                    message.setPositionAccount("9301152519099");
                    message.setOrderQty(random.nextInt(1000000) + 100000);
                    message.setCumQty(message.getOrderQty() / 2);
                    message.setAvgPx(150.0);
                    message.setText("BUY NVX");
                    message.setOrderID("123456789012345");
                    message.setOrdStatus(com.neeve.perf.messages.xbuf.CharEnum.Value2);
                    message.setListID("123456789012345");
                    message.setComplianceID("123456789012345");
                    message.setLegalEntity(com.neeve.perf.messages.xbuf.StringEnum.Value2);
                    message.setCurrency("USD");
                    message.setExpireTime(ts);
                    message.setLeavesQty(5000);
                    message.setSentQty(10000);
                    message.setOpenQty(10000);
                    message.setSecurityID("ABC");
                    message.setSecurityIDSource(com.neeve.perf.messages.xbuf.StringEnum.Value2);
                    message.setSecurityAltID("IBM");
                    message.setSecurityAltIDSource(com.neeve.perf.messages.xbuf.StringEnum.Value2);
                    message.setOrdType(com.neeve.perf.messages.xbuf.CharEnum.Value2);
                    message.setClientID("123456789012345");
                    message.setEnteringTrader("PumaSimulator");
                    message.setStrikePrice(102.0);
                    message.setCreateTime(ts);
                    message.setMaxFloor(92.0);
                    message.setTransactTime(ts);
                    message.setPortfolioType(com.neeve.perf.messages.xbuf.IntEnum.Value2);
                    message.setOrderCapacity(com.neeve.perf.messages.xbuf.CharEnum.Value2);
                    message.setOrderEventReason(com.neeve.perf.messages.xbuf.IntEnum.Value2);
                    message.setCmtdCrossQty(42.0);
                    message.setExecutePricedSum(36.0);
                    message.setExDestination("NYSE");
                    message.setOwningTrader("Nobody");
                    message.setInClOrdID(message.getOrderID());
                    message.setParentChildType(com.neeve.perf.messages.xbuf.CharEnum.Value2);
                    return message;
                }

            default:
                return null;
        }
    }

    final private static IRogMessage createOrderEvent102Message(final AdmEncodingType encodingType, final boolean sparse) {
        switch (encodingType) {
            case Xbuf:
                {
                    com.neeve.perf.messages.xbuf.OrderEventPopulatedFixlenAsRequiredOrderOptimizedStringsAsEnum message = com.neeve.perf.messages.xbuf.OrderEventPopulatedFixlenAsRequiredOrderOptimizedStringsAsEnum.create();
                    if (sparse) {
                        throw new UnsupportedOperationException("Sparse interest support is not currently supported");
                    }
                    final Date ts = new Date();
                    message.setSide(com.neeve.perf.messages.xbuf.CharEnum.Value2);
                    message.setLastQty(10000);
                    message.setPositionAccount(com.neeve.perf.messages.xbuf.StringEnum.Value2);
                    message.setOrderQty(random.nextInt(1000000) + 100000);
                    message.setCumQty(message.getOrderQty() / 2);
                    message.setAvgPx(150.0);
                    message.setText("BUY NVX");
                    message.setOrderID(com.neeve.perf.messages.xbuf.StringEnum.Value2);
                    message.setOrdStatus(com.neeve.perf.messages.xbuf.CharEnum.Value2);
                    message.setListID(com.neeve.perf.messages.xbuf.StringEnum.Value2);
                    message.setComplianceID(com.neeve.perf.messages.xbuf.StringEnum.Value2);
                    message.setLegalEntity(com.neeve.perf.messages.xbuf.StringEnum.Value2);
                    message.setCurrency(com.neeve.perf.messages.xbuf.StringEnum.Value2);
                    message.setExpireTime(ts);
                    message.setLeavesQty(5000);
                    message.setSentQty(10000);
                    message.setOpenQty(10000);
                    message.setSecurityID(com.neeve.perf.messages.xbuf.StringEnum.Value2);
                    message.setSecurityIDSource(com.neeve.perf.messages.xbuf.StringEnum.Value2);
                    message.setSecurityAltID(com.neeve.perf.messages.xbuf.StringEnum.Value2);
                    message.setSecurityAltIDSource(com.neeve.perf.messages.xbuf.StringEnum.Value2);
                    message.setOrdType(com.neeve.perf.messages.xbuf.CharEnum.Value2);
                    message.setClientID(com.neeve.perf.messages.xbuf.StringEnum.Value2);
                    message.setEnteringTrader("PumaSimulator");
                    message.setStrikePrice(102.0);
                    message.setCreateTime(ts);
                    message.setMaxFloor(92.0);
                    message.setTransactTime(ts);
                    message.setPortfolioType(com.neeve.perf.messages.xbuf.IntEnum.Value2);
                    message.setOrderCapacity(com.neeve.perf.messages.xbuf.CharEnum.Value2);
                    message.setOrderEventReason(com.neeve.perf.messages.xbuf.IntEnum.Value2);
                    message.setCmtdCrossQty(42.0);
                    message.setExecutePricedSum(36.0);
                    message.setExDestination(com.neeve.perf.messages.xbuf.StringEnum.Value2);
                    message.setOwningTrader("Nobody");
                    message.setInClOrdID(message.getOrderID());
                    message.setParentChildType(com.neeve.perf.messages.xbuf.CharEnum.Value2);
                    return message;
                }

            case Protobuf:
                {
                    com.neeve.perf.messages.proto.OrderEventStringsAsEnum message = com.neeve.perf.messages.proto.OrderEventStringsAsEnum.create();
                    final Date ts = new Date();
                    message.setSide(com.neeve.perf.messages.proto.CharEnum.Value2);
                    message.setLastQty(10000);
                    message.setPositionAccount(com.neeve.perf.messages.proto.StringEnum.Value2);
                    message.setOrderQty(random.nextInt(1000000) + 100000);
                    message.setCumQty(message.getOrderQty() / 2);
                    message.setAvgPx(150.0);
                    message.setText("BUY NVX");
                    message.setOrderID(com.neeve.perf.messages.proto.StringEnum.Value2);
                    message.setOrdStatus(com.neeve.perf.messages.proto.CharEnum.Value2);
                    message.setListID(com.neeve.perf.messages.proto.StringEnum.Value2);
                    message.setComplianceID(com.neeve.perf.messages.proto.StringEnum.Value2);
                    message.setLegalEntity(com.neeve.perf.messages.proto.StringEnum.Value2);
                    message.setCurrency(com.neeve.perf.messages.proto.StringEnum.Value2);
                    message.setExpireTime(ts);
                    message.setLeavesQty(5000);
                    message.setSentQty(10000);
                    message.setOpenQty(10000);
                    message.setSecurityID(com.neeve.perf.messages.proto.StringEnum.Value2);
                    message.setSecurityIDSource(com.neeve.perf.messages.proto.StringEnum.Value2);
                    message.setSecurityAltID(com.neeve.perf.messages.proto.StringEnum.Value2);
                    message.setSecurityAltIDSource(com.neeve.perf.messages.proto.StringEnum.Value2);
                    message.setOrdType(com.neeve.perf.messages.proto.CharEnum.Value2);
                    message.setClientID(com.neeve.perf.messages.proto.StringEnum.Value2);
                    message.setEnteringTrader("PumaSimulator");
                    message.setStrikePrice(102.0);
                    message.setCreateTime(ts);
                    message.setMaxFloor(92.0);
                    message.setTransactTime(ts);
                    message.setPortfolioType(com.neeve.perf.messages.proto.IntEnum.Value2);
                    message.setOrderCapacity(com.neeve.perf.messages.proto.CharEnum.Value2);
                    message.setOrderEventReason(com.neeve.perf.messages.proto.IntEnum.Value2);
                    message.setCmtdCrossQty(42.0);
                    message.setExecutePricedSum(36.0);
                    message.setExDestination(com.neeve.perf.messages.proto.StringEnum.Value2);
                    message.setOwningTrader("Nobody");
                    message.setInClOrdID(message.getOrderID());
                    message.setParentChildType(com.neeve.perf.messages.proto.CharEnum.Value2);
                    return message;
                }

            default:
                return null;
        }
    }

    final public static IRogMessage createMessage(final int fieldCount, final int pctPopulate, final AdmEncodingType encodingType, final boolean sparse) {
        switch (fieldCount) {
            case 1:
                return create1FieldMessage(pctPopulate, encodingType, sparse);

            case 2:
                return create2FieldMessage(pctPopulate, encodingType, sparse);

            case 4:
                return create4FieldMessage(pctPopulate, encodingType, sparse);

            case 8:
                return create8FieldMessage(pctPopulate, encodingType, sparse);

            case 16:
                return create16FieldMessage(pctPopulate, encodingType, sparse);

            case 32:
                return create32FieldMessage(pctPopulate, encodingType, sparse);

            case 64:
                return create64FieldMessage(pctPopulate, encodingType, sparse);

            case 128:
                return create128FieldMessage(pctPopulate, encodingType, sparse);

            case 99:
                return createOrderEvent99Message(encodingType, sparse);

            case 100:
                return createOrderEvent100Message(encodingType, sparse);

            case 101:
                return createOrderEvent101Message(encodingType, sparse);

            case 102:
                return createOrderEvent102Message(encodingType, sparse);

            default:
                throw new RuntimeException("invalid field count [" + fieldCount + "]");
        }
    }

    final public static IRogMessage createBlobMessage(final int size) {
        com.neeve.perf.messages.quark.BlobMessage message = com.neeve.perf.messages.quark.BlobMessage.create();
        for (int i = 0 ; i <  size ; i++) {
            message.addBlob((byte)0);
        }
        return message;
    }
}
