# ADR-002: Gateway simulation

Status: Accepted for assessment build

A local adapter simulator is used so the project can be run and tested without merchant accounts or payment credentials. It provides a safe boundary for later official Razorpay, Stripe, PayU and UPI adapters. No real charge can be created by this implementation.
