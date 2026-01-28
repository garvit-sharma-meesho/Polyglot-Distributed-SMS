package model

import "time"

type SmsLog struct {
	PhoneNumber string    `json:"phoneNumber" bson:"phone_number"`
	Message     string    `json:"message" bson:"message"`
	Timestamp   time.Time `json:"timestamp" bson:"timestamp"`
}
