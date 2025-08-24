package com.myorg;

import com.myorg.infra.ResumeSystemStackProps;
import software.amazon.awscdk.App;
import software.amazon.awscdk.Environment;


public class ResumeSystemApp {
    public static void main(final String[] args) {
        App app = new App();

        String account = System.getenv("CDK_DEFAULT_ACCOUNT");
        String region  = System.getenv("CDK_DEFAULT_REGION");

        new ResumeSystemStack(app, "ResumeSystemStack", new ResumeSystemStackProps() {
            @Override public String bucketSuffix() { return "demo-" + account; }
            @Override public Environment getEnv() { return Environment.builder().account(account).region(region).build(); }
        });

        app.synth();
    }
}

