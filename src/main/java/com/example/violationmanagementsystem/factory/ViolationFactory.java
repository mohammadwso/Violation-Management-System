package com.example.violationmanagementsystem.factory;

import com.example.violationmanagementsystem.dto.internal.ViolationDraft;
import com.example.violationmanagementsystem.dto.message.ViolationMessage;
import com.example.violationmanagementsystem.entity.Violation;
import com.example.violationmanagementsystem.enums.SourceCode;
import jakarta.validation.Validator;


public interface ViolationFactory<M extends ViolationMessage, E extends Violation> {

    SourceCode source();

    ViolationDraft toDraft(M violationMessage);

    E newEntity(M violationMessage);

    boolean alreadyIngested(M violationMessage);
}
