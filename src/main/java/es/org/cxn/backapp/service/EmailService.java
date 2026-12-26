package es.org.cxn.backapp.service;

/*-
 * #%L
 * CXN-back-app
 * %%
 * Copyright (C) 2022 - 2026 Círculo Xadrez Narón
 * %%
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * 
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 * 
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 * #L%
 */

import java.util.List;

/**
 * Interface for sending emails. Email delivery failures are logged and do not
 * propagate to business operations.
 */
public interface EmailService {

        /**
         * Sends a message to the old and new member email addresses.
         *
         * @param oldEmail   the member's old email.
         * @param newEmail   the member's new email.
         * @param memberName the member's complete name.
         */
        void sendChangeEmail(String oldEmail, String newEmail, String memberName);

        /**
         * Sends an email to a user who has been deleted.
         *
         * @param toEmail    the user's email.
         * @param memberName the member's complete name.
         */
        void sendDeletedUser(String toEmail, String memberName);

        /**
         * Sends a generated payment notification.
         *
         * @param toEmail            the recipient's email address.
         * @param memberName         the member's name.
         * @param paymentTitle       the payment title.
         * @param paymentDescription the payment description.
         * @param paymentAmount      the payment amount.
         */
        void sendGeneratedPayment(String toEmail, String memberName, String paymentTitle,
                        String paymentDescription, String paymentAmount);

        /**
         * Sends a payment confirmation email.
         *
         * @param toEmail         the recipient's email address.
         * @param memberName      the member's name.
         * @param paymentQuantity the payment amount.
         * @param reason          the payment description.
         */
        void sendPaymentConfirmation(String toEmail, String memberName, String paymentQuantity, String reason);

        /**
         * Sends a password recovery email.
         *
         * @param toEmail      the recipient's email address.
         * @param completeName the user's full name.
         * @param magicLink    the password recovery link.
         */
        void sendRecoverPasswordEmail(String toEmail, String completeName, String magicLink);

        /**
         * Sends a sign-up email.
         *
         * @param toEmail the recipient's email address.
         * @param subject the email subject.
         * @param body    the email body.
         */
        void sendSignUp(String toEmail, String subject, String body);

        /**
         * Sends an unsubscribe email.
         *
         * @param toEmail    the recipient's email address.
         * @param memberName the member's complete name.
         */
        void sendUnsubscribe(String toEmail, String memberName);

        /**
         * Sends a welcome email to newly approved members.
         *
         * @param toEmail    the recipient's email address.
         * @param memberName the member's name.
         */
        void sendWelcome(String toEmail, String memberName);

        /**
         * Sends an organization notification when a new user registers.
         *
         * @param recipients  the configured notification email addresses.
         * @param memberName  the newly registered user's full name.
         * @param memberEmail the newly registered user's email address.
         */
        void sendNewUserNotification(List<String> recipients, String memberName, String memberEmail);

        /**
         * Sends an organization notification when a new chess question is submitted.
         *
         * @param recipients  the configured notification email addresses.
         * @param senderEmail the email address of the person submitting the question.
         * @param category    the question category.
         * @param topic       the question topic.
         * @param message     the question content.
         */
        void sendNewChessQuestionNotification(
                        List<String> recipients,
                        String senderEmail,
                        String category,
                        String topic,
                        String message);

}
