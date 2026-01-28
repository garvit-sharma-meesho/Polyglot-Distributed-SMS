package storage

import (
	"context"

	"github.com/garvit-sharma-meesho/sms-go-consumer/internal/model"
)

type Repository interface {
	SaveSmsLog(smsLog model.SmsLog) error
	GetMessageByUserID(ctx context.Context, userID string) ([]model.SmsLog, error)
	Close()
}
