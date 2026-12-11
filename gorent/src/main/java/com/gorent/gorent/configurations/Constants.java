package com.gorent.gorent.configurations;

import com.gorent.gorent.entity.User;

public final class Constants {
    private Constants() {
    }

    public final static class Session {
        private Session() {
        }

        public final static class Attributes {
            private Attributes() {
            }

            public final static String OTP_ID = "OTP_ID";
            public final static String VERIFIED = "VERIFIED";
            public final static String VERIFIED_EXPIRE = "VERIFIED_EXPIRE";
            public final static String NEW_EMAIL = "NEW_EMAIL";
        }

        public final static class Roles {
            private Roles() {
            }

            public static final String BASIC_USER = "USER";

            public final static class Registration {
                private Registration() {
                }

                public final static String STARTED = "REG_STARTED";
                public final static Integer STARTED_INACTIVITY = 15 * 60; // 15 minutes
                public final static String VERIFIED = "REG_VERIFIED";
                public final static Integer VERIFIED_INACTIVITY = 15 * 60; // 15 minutes
                public final static User.AccountStatus DEFAULT_ACCOUNT_STATUS = User.AccountStatus.ACTIVE;
            }

            public final static class Login {
                private Login() {
                }

                public final static String STARTED = "LOGIN_STARTED";
                public final static Integer STARTED_INACTIVITY = 15 * 60; // 15 minutes
            }
        }
    }

    public final static class Defaults {
        private Defaults() {}
        public final static Integer DEFAULT_DELETE_PENDING_TIME_IN_MINUTES = 10; // 10 Minutes
    }
}
