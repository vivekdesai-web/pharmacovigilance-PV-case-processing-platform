package com.pvcase.processor.model;

import java.util.Objects;

public enum FieldMergeStatus {
    UNCHANGED {
        @Override
        public MergedFieldData merge(FieldData current, FieldData followUp) {
            return create(followUp, "unchanged", null);
        }
    },
    OVERRIDDEN {
        @Override
        public MergedFieldData merge(FieldData current, FieldData followUp) {
            return create(followUp, "overridden", current.getValue());
        }
    },
    NEW {
        @Override
        public MergedFieldData merge(FieldData current, FieldData followUp) {
            return create(followUp, "new", null);
        }
    },
    RETAINED {
        @Override
        public MergedFieldData merge(FieldData current, FieldData followUp) {
            return create(current, "retained", null);
        }
    };

    public abstract MergedFieldData merge(FieldData current, FieldData followUp);

    protected MergedFieldData create(FieldData source, String status, Object previousValue) {
        MergedFieldData mfd = new MergedFieldData();
        mfd.setValue(source.getValue());
        mfd.setConfidence(source.getConfidence());
        mfd.setSource(source.getSource());
        mfd.setStatus(status);
        mfd.setPreviousValue(previousValue);
        return mfd;
    }

    public static FieldMergeStatus determine(FieldData current, FieldData followUp) {
        if (current == null && followUp != null) return NEW;
        if (current != null && followUp == null) return RETAINED;
        if (current != null && followUp != null) {
            return Objects.equals(current.getValue(), followUp.getValue()) ? UNCHANGED : OVERRIDDEN;
        }
        throw new IllegalArgumentException("Both current and followUp fields cannot be null");
    }
}
