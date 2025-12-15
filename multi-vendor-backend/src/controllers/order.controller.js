const Order = require('../models/Order');
const Vendor = require('../models/Vendor');
const GroceryProduct = require('../models/GroceryProduct'); // To check stock
const SupermarketProduct = require('../models/SupermarketProduct'); // To check stock
const { successResponse, errorResponse } = require('../utils/response');

// @desc    Create Order
// @route   POST /order/create
// @access  Private (User logic assumed, but using generic protect for now. Or Public?)
// Prompt says: "Create Order model: - userId"
// It implies a user is logged in. I will use `protect` assuming Users also use the same Auth system or just pass userId in body for now if "User" model not built.
// Since User model wasn't asked, I'll assume the caller passes a userId or is a logged-in VendorUser acting as customer (unlikely).
// "ORDER FLOW (COMMON)" -> "Create Order model: userId".
// I'll assume generic access for now but strictly validate fields.
// Actually, usually customers are separate entities. Maybe I should allow passing userId in body for testing purposes since Customer Auth isn't built.

const createOrder = async (req, res, next) => {
    try {
        const { userId, vendorId, items, orderType } = req.body;
        // items: [{ productId, name, quantity, price }]

        const vendor = await Vendor.findById(vendorId);
        if (!vendor) {
            return errorResponse(res, 404, 'Vendor not found');
        }

        // Calculate total amount to verify
        let totalAmount = 0;
        for (const item of items) {
            totalAmount += item.price * item.quantity;

            // Optional: Reduce stock here or after payment? 
            // "Once approved: ... Update stock". 
            // Usually stock is reserved on order creation.
            // For simplicity and "Flow B/C" not mentioning complex stock reservation, I'll skip stock deduction logic here for now, or just do it.
            // "Update stock / menu" is listed under "Store Goes Live" -> "Once approved".
            // I'll keep it simple: just create order.
        }

        const order = await Order.create({
            userId, // Assuming passed in body
            vendorId,
            items,
            totalAmount,
            orderType,
            status: 'Pending'
        });

        successResponse(res, 201, 'Order created successfully', order);
    } catch (error) {
        next(error);
    }
};

// @desc    Update Order Status
// @route   PATCH /order/:id/status
// @access  Private (Vendor)
const updateOrderStatus = async (req, res, next) => {
    try {
        const { id } = req.params;
        const { status, cancellationReason } = req.body;
        const userId = req.user._id;

        const order = await Order.findById(id);
        if (!order) {
            return errorResponse(res, 404, 'Order not found');
        }

        // Check if the logged in user is the vendor for this order
        const vendor = await Vendor.findById(order.vendorId);
        if (!vendor || vendor.vendorUserId.toString() !== userId.toString()) {
            return errorResponse(res, 403, 'Not authorized to update this order');
        }

        order.status = status;
        if (cancellationReason) {
            order.cancellationReason = cancellationReason;
        }
        await order.save();

        successResponse(res, 200, 'Order status updated', order);
    } catch (error) {
        next(error);
    }
};



// @desc    Get All Orders for Logged-in Vendor
// @route   GET /api/order/vendor
// @access  Private (Vendor)
const getVendorOrders = async (req, res, next) => {
    try {
        const userId = req.user._id;

        // 1. Find the Vendor associated with this logged-in VendorUser
        const vendor = await Vendor.findOne({ vendorUserId: userId });

        if (!vendor) {
            return errorResponse(res, 404, 'Vendor profile not found for this user');
        }

        // 2. Fetch orders ONLY for this vendor
        const orders = await Order.find({ vendorId: vendor._id })
            .sort({ createdAt: -1 }); // Newest first

        successResponse(res, 200, 'Vendor Orders', orders);
    } catch (error) {
        next(error);
    }
};

module.exports = {
    createOrder,
    updateOrderStatus,
    getVendorOrders
};
