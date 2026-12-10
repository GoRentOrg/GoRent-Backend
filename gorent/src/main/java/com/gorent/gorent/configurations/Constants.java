package com.gorent.gorent.configurations;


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
        }

        public final static class Roles {
            private Roles() {
            }

            public static final String BASIC_USER = "USER";

            public final static class Registration {
                private Registration() {
                }

                public final static String STARTED = "REG_STARTED";
                public final static String VERIFIED = "REG_VERIFIED";
            }

            public final static class Login {
                private Login() {
                }

                public final static String STARTED = "LOGIN_STARTED";
            }
        }
    }
}
