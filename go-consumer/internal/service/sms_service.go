package service

import (
	"context"
	"log"

	"github.com/garvit-sharma-meesho/sms-go-consumer/internal/model"
	"github.com/garvit-sharma-meesho/sms-go-consumer/internal/storage"
)

type SmsService interface {
	GetMessageForUser(ctx context.Context, userID string) ([]model.SmsLog, error)
}

type smsService struct {
	repo storage.Repository
}

func NewSmsService(repo storage.Repository) SmsService {
	return &smsService{
		repo: repo,
	}
}

func (s *smsService) GetMessageForUser(ctx context.Context, userID string) ([]model.SmsLog, error) {
	log.Printf("Getting messages for user: %s", userID)
	return s.repo.GetMessageByUserID(ctx, userID)
}
