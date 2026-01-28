package storage

import (
	"context"
	"log"
	"time"

	"github.com/garvit-sharma-meesho/sms-go-consumer/internal/model"
	"go.mongodb.org/mongo-driver/bson"
	"go.mongodb.org/mongo-driver/mongo"
	"go.mongodb.org/mongo-driver/mongo/options"
)

const (
	connectionTimeout = 10 * time.Second
	saveSmsTimeout    = 5 * time.Second
)

type mongoRepository struct {
	client     *mongo.Client
	collection *mongo.Collection
}

func NewMongoRepository(uri, db, coll string) (Repository, error) {
	ctx, cancel := context.WithTimeout(context.Background(), 10*connectionTimeout)
	defer cancel()

	client, err := mongo.Connect(ctx, options.Client().ApplyURI(uri))
	if err != nil {
		return nil, err
	}

	return &mongoRepository{
		client:     client,
		collection: client.Database(db).Collection(coll),
	}, nil
}

func (r *mongoRepository) SaveSmsLog(smsLog model.SmsLog) error {
	ctx, cancel := context.WithTimeout(context.Background(), saveSmsTimeout)
	defer cancel()

	_, err := r.collection.InsertOne(ctx, smsLog)
	return err
}

func (r *mongoRepository) GetMessageByUserID(ctx context.Context, userID string) ([]model.SmsLog, error) {
	var messages []model.SmsLog

	//userID is the phone number
	filter := bson.M{"phone_number": userID}

	cursor, err := r.collection.Find(ctx, filter)

	if err != nil {
		return nil, err
	}
	defer cursor.Close(ctx)

	if err := cursor.All(ctx, &messages); err != nil {
		return nil, err
	}

	log.Printf("Found %d messages for user: %s", len(messages), userID)

	return messages, nil
}

func (r *mongoRepository) Close() {
	r.client.Disconnect(context.Background())
}
