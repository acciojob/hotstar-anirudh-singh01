package com.driver.services;

import com.driver.EntryDto.SubscriptionEntryDto;
import com.driver.model.Subscription;
import com.driver.model.SubscriptionType;
import com.driver.model.User;
import com.driver.repository.SubscriptionRepository;
import com.driver.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class SubscriptionService {

    @Autowired
    SubscriptionRepository subscriptionRepository;

    @Autowired
    UserRepository userRepository;

    public Integer buySubscription(SubscriptionEntryDto subscriptionEntryDto) {

        // Save The subscription Object into the Db and return the total Amount that
        // user has to pay
        User user = userRepository.findById(subscriptionEntryDto.getUserId()).get();

        int totalAmount = 0;
        SubscriptionType type = subscriptionEntryDto.getSubscriptionType();
        int screens = subscriptionEntryDto.getNoOfScreensRequired();

        if (type == SubscriptionType.BASIC) {
            totalAmount = 500 + (200 * screens);
        } else if (type == SubscriptionType.PRO) {
            totalAmount = 800 + (250 * screens);
        } else if (type == SubscriptionType.ELITE) {
            totalAmount = 1000 + (350 * screens);
        }

        Subscription subscription = new Subscription();
        subscription.setSubscriptionType(type);
        subscription.setNoOfScreensSubscribed(screens);
        subscription.setTotalAmountPaid(totalAmount);
        subscription.setStartSubscriptionDate(new Date());
        subscription.setUser(user);

        user.setSubscription(subscription);
        userRepository.save(user);

        return totalAmount;
    }

    public Integer upgradeSubscription(Integer userId) throws Exception {

        // If you are already at an ElITE subscription : then throw Exception ("Already
        // the best Subscription")
        // In all other cases just try to upgrade the subscription and tell the
        // difference of price that user has to pay
        // update the subscription in the repository
        User user = userRepository.findById(userId).get();
        Subscription subscription = user.getSubscription();

        if (subscription == null) {
            throw new Exception("User has no subscription");
        }

        SubscriptionType currentType = subscription.getSubscriptionType();
        int screens = subscription.getNoOfScreensSubscribed();

        int currentCost = subscription.getTotalAmountPaid();
        int newCost = 0;

        if (currentType == SubscriptionType.ELITE) {
            throw new Exception("Already the best Subscription");
        }
        if (currentType == SubscriptionType.BASIC) {
            newCost = 800 + (250 * screens);
            subscription.setSubscriptionType(SubscriptionType.PRO);
        } else if (currentType == SubscriptionType.PRO) {
            newCost = 1000 + (350 * screens);
            subscription.setSubscriptionType(SubscriptionType.ELITE);
        }

        int diff = newCost - currentCost;
        subscription.setTotalAmountPaid(newCost);
        subscriptionRepository.save(subscription);

        return diff;
    }

    public Integer calculateTotalRevenueOfHotstar() {

        // We need to find out total Revenue of hotstar : from all the subscriptions
        // combined
        // Hint is to use findAll function from the SubscriptionDb
        List<Subscription> subscriptions = subscriptionRepository.findAll();
        int totalRevenue = 0;
        for (Subscription s : subscriptions) {
            totalRevenue += s.getTotalAmountPaid();
        }

        return totalRevenue;
    }

}
