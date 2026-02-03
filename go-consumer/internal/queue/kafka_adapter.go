package queue

import (
	"context"
	"encoding/json"
	"log"

	"github.com/garvit-sharma-meesho/sms-go-consumer/internal/model"
	"github.com/garvit-sharma-meesho/sms-go-consumer/internal/storage"
	"github.com/segmentio/kafka-go"
)

type kafkaConsumer struct {
	reader *kafka.Reader
	repo   storage.Repository
}

func NewKafkaConsumer(brokers []string, topic, groupID string, repo storage.Repository) Consumer {
	return &kafkaConsumer{
		reader: kafka.NewReader(kafka.ReaderConfig{
			Brokers: brokers,
			Topic:   topic,
			GroupID: groupID,
		}),
		repo: repo,
	}
}

func (c *kafkaConsumer) Start(ctx context.Context) error {
	log.Println("Kfka Consumer started...")
	for {
		log.Printf("Fetching message...")
		m, err := c.reader.FetchMessage(ctx)
		if err != nil {
			return err
		}

		var smsLog model.SmsLog
		if err := json.Unmarshal(m.Value, &smsLog); err != nil {
			log.Printf("Skip invalid message: %v", err)
			continue
		}

		if err := c.repo.SaveSmsLog(smsLog); err != nil {
			log.Printf("Sorage error: %v", err)
			continue
		}

		c.reader.CommitMessages(ctx, m)
	}
}

func (c *kafkaConsumer) Close() error {
	return c.reader.Close()
}
