angular.module("walletApp").controller("transactionsController", ["$scope", "$location", "httpService", function ($scope, $location, httpService) {

    $scope.transactions = [];

    httpService.getAllTransactions().then(function (response) {
        $scope.transactions = response.data.transactions;
        console.log(response);

    }).catch(function (error) {
        console.log(error);
        alert("Something went wrong!");
    })

    $scope.getColour = function (transactionType) {
        if (transactionType === "BUY" || transactionType === "TRANSFER IN") {
            return "green";
        } else if (transactionType === "SELL" || transactionType === "TRANSFER OUT") {
            return "red";
        }
    }

    $scope.back = function () {
        $location.path("/portfolio");
    }
}]);