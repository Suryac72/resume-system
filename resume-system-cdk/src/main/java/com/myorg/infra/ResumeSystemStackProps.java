package com.myorg.infra;

import software.amazon.awscdk.StackProps;

public interface ResumeSystemStackProps extends StackProps {
    String bucketSuffix();
}

