[condition][]There is a customer with tier "{tier}"=$c : Customer( tier == "{tier}" )
[condition][]and email ending in "{domain}"=Customer( this == $c, email != null, email matches ".*{domain}" )
[consequence][]Mark the customer as a high spender=modify($c) { setHighSpender(true) };
