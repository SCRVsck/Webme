package com.webme.websocket;

/**
 * Point-to-point STOMP Topic destinations.
 * Bypasses /user/queue user-destination resolution (unreliable in some environments)
 * by using user-exclusive topics with SUBSCRIBE validation.
 */
public final class StompWsTopics {

    private static final String PRIV_MSG = "/topic/priv.";
    private static final String PRIV_ACK = "/topic/privack.";
    private static final String TYPING = "/topic/typing.";
    private static final String READ_RECEIPT = "/topic/read.";
    private static final String REACTION = "/topic/reaction.";
    private static final String NOTIFICATION = "/topic/notification.";
    private static final String CALL = "/topic/call.";

    private StompWsTopics() {}

    public static String privateMessagesDest(long userId) {
        return PRIV_MSG + userId;
    }

    public static String privateAckDest(long userId) {
        return PRIV_ACK + userId;
    }

    public static String typingDest(long userId) {
        return TYPING + userId;
    }

    public static String readReceiptDest(long userId) {
        return READ_RECEIPT + userId;
    }

    public static String reactionDest(long userId) {
        return REACTION + userId;
    }

    public static String notificationDest(long userId) {
        return NOTIFICATION + userId;
    }

    public static String callDest(long userId) {
        return CALL + userId;
    }

    public static boolean isPrivateSubscribe(String destination) {
        return destination != null && destination.startsWith(PRIV_MSG) && !destination.startsWith(PRIV_ACK);
    }

    public static boolean isPrivateAckSubscribe(String destination) {
        return destination != null && destination.startsWith(PRIV_ACK);
    }

    /** Parse userId suffix from any user-restricted topic. Returns null if destination is not a restricted topic. */
    public static Long parseRestrictedUserSuffix(String destination) {
        if (destination == null) {
            return null;
        }
        String prefixToStrip = null;
        if (destination.startsWith(PRIV_MSG) && !destination.startsWith(PRIV_ACK)) {
            prefixToStrip = PRIV_MSG;
        } else if (destination.startsWith(PRIV_ACK)) {
            prefixToStrip = PRIV_ACK;
        } else if (destination.startsWith(TYPING)) {
            prefixToStrip = TYPING;
        } else if (destination.startsWith(READ_RECEIPT)) {
            prefixToStrip = READ_RECEIPT;
        } else if (destination.startsWith(REACTION)) {
            prefixToStrip = REACTION;
        } else if (destination.startsWith(NOTIFICATION)) {
            prefixToStrip = NOTIFICATION;
        } else if (destination.startsWith(CALL)) {
            prefixToStrip = CALL;
        } else {
            return null;
        }
        try {
            return Long.parseLong(destination.substring(prefixToStrip.length()));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
